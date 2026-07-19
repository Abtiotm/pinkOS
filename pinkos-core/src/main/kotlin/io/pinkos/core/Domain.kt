package io.pinkos.core

import java.time.Instant

enum class Role { SYSTEM, USER, ASSISTANT, TOOL }
data class Message(val role: Role, val content: String, val toolCallId: String? = null)
data class Profile(val name: String, val provider: String, val model: String, val maxIterations: Int = 10)
data class ToolCall(val id: String, val name: String, val arguments: String)
data class ModelReply(val content: String, val toolCalls: List<ToolCall> = emptyList(), val promptTokens: Int = 0, val completionTokens: Int = 0)
data class Session(val id: String, val profile: Profile, val messages: MutableList<Message> = mutableListOf())
data class ToolResult(val success: Boolean, val content: String, val error: String? = null, val retryable: Boolean = false)
data class LlmCallRecord(val sessionId: String, val provider: String, val model: String, val promptTokens: Int, val completionTokens: Int, val success: Boolean, val errorMessage: String?, val durationMs: Long, val createdAt: Instant = Instant.now())
data class ToolInvocationRecord(val sessionId: String, val toolName: String, val inputJson: String, val resultJson: String, val success: Boolean, val errorMessage: String?, val durationMs: Long, val createdAt: Instant = Instant.now())

fun interface ProviderService { fun generate(profile: Profile, messages: List<Message>, tools: List<OryxTool>): ModelReply }
interface AuditStore { fun recordLlmCall(record: LlmCallRecord); fun recordToolInvocation(record: ToolInvocationRecord) }
interface OryxTool { val name: String; val description: String; val inputSchema: String; fun execute(inputJson: String): ToolResult }
