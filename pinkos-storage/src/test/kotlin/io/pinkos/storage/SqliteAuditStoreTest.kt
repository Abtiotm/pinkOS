package io.pinkos.storage

import io.pinkos.core.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.sql.DriverManager

class SqliteAuditStoreTest {
    @Test fun `persists both audit stages`() { val db=Files.createTempFile("pinkos",".db"); val store=SqliteAuditStore(db); store.recordLlmCall(LlmCallRecord("s","p","m",1,2,true,null,3)); store.recordToolInvocation(ToolInvocationRecord("s","t","{}","{}",true,null,2)); DriverManager.getConnection("jdbc:sqlite:${db.toAbsolutePath()}").use { c -> assertEquals(1,c.createStatement().executeQuery("select count(*) from llm_calls where success = 1").getInt(1)); assertEquals(1,c.createStatement().executeQuery("select count(*) from tool_invocations").getInt(1)) } }
}
