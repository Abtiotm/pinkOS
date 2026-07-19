package io.pinkos.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ReActLoopTest {
    @Test fun `executes tool then returns final response`() {
        val records = InMemoryAudit()
        val tool = object : OryxTool { override val name="echo"; override val description="echo"; override val inputSchema="{}"; override fun execute(inputJson:String)=ToolResult(true,inputJson) }
        var calls = 0
        val provider = ProviderService { _, _, _ -> if (calls++ == 0) ModelReply("calling", listOf(ToolCall("1","echo","hello"))) else ModelReply("done") }
        val session = Session("s1", Profile("agent","test","model"))
        assertEquals("done", ReActLoop(provider, ToolExecutor(mapOf("echo" to tool), records), records).run(session, "start"))
        assertEquals(1, records.tools)
        assertEquals(2, records.llms)
    }
    @Test fun `audits failed provider calls`() {
        val records = InMemoryAudit()
        val provider = ProviderService { _, _, _ -> error("provider unavailable") }
        val session = Session("s1", Profile("agent", "test", "model"))
        org.junit.jupiter.api.assertThrows<IllegalStateException> {
            ReActLoop(provider, ToolExecutor(emptyMap(), records), records).run(session, "start")
        }
        assertEquals(false, records.lastLlmSuccess)
    }

    private class InMemoryAudit : AuditStore {
        var llms = 0
        var tools = 0
        var lastLlmSuccess: Boolean? = null
        override fun recordLlmCall(record: LlmCallRecord) { llms++; lastLlmSuccess = record.success }
        override fun recordToolInvocation(record: ToolInvocationRecord) { tools++ }
    }
}
