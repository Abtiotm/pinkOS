package io.pinkos.core

private fun elapsedMillis(started: Long): Long = (System.nanoTime() - started) / 1_000_000

class ToolExecutor(private val tools: Map<String, OryxTool>, private val auditStore: AuditStore) {
    fun available(names: Set<String> = tools.keys): List<OryxTool> = names.mapNotNull(tools::get)
    fun execute(sessionId: String, call: ToolCall): ToolResult {
        val started = System.nanoTime()
        val result = runCatching { tools[call.name]?.execute(call.arguments) ?: ToolResult(false, "", "Unknown tool: ${call.name}") }
            .getOrElse { ToolResult(false, "", it.message ?: it.javaClass.simpleName) }
        auditStore.recordToolInvocation(ToolInvocationRecord(sessionId, call.name, call.arguments, result.content, result.success, result.error, elapsedMillis(started)))
        return result
    }
}

class ReActLoop(private val provider: ProviderService, private val toolExecutor: ToolExecutor, private val auditStore: AuditStore) {
    fun run(session: Session, input: String): String {
        session.messages += Message(Role.USER, input)
        repeat(session.profile.maxIterations) {
            val tools = toolExecutor.available()
            val started = System.nanoTime()
            val reply = try {
                provider.generate(session.profile, session.messages.toList(), tools).also {
                    auditStore.recordLlmCall(
                        LlmCallRecord(
                            session.id,
                            session.profile.provider,
                            session.profile.model,
                            it.promptTokens,
                            it.completionTokens,
                            true,
                            null,
                            elapsedMillis(started)
                        )
                    )
                }
            } catch (error: Exception) {
                auditStore.recordLlmCall(
                    LlmCallRecord(
                        session.id,
                        session.profile.provider,
                        session.profile.model,
                        0,
                        0,
                        false,
                        error.message ?: error.javaClass.simpleName,
                        elapsedMillis(started)
                    )
                )
                throw error
            }
            session.messages += Message(Role.ASSISTANT, reply.content)
            if (reply.toolCalls.isEmpty()) return reply.content
            reply.toolCalls.forEach { call ->
                val result = toolExecutor.execute(session.id, call)
                session.messages += Message(Role.TOOL, if (result.success) result.content else result.error.orEmpty(), call.id)
            }
        }
        return "Agent stopped after ${session.profile.maxIterations} iterations"
    }
}
