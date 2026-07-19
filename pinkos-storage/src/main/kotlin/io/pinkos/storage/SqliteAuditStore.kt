package io.pinkos.storage

import io.pinkos.core.AuditStore
import io.pinkos.core.LlmCallRecord
import io.pinkos.core.ToolInvocationRecord
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

class SqliteAuditStore(database: Path) : AuditStore {
    private val url = "jdbc:sqlite:${database.toAbsolutePath()}"

    init {
        database.parent?.let(Files::createDirectories)
        connection().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """CREATE TABLE IF NOT EXISTS tool_invocations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        session_id TEXT NOT NULL,
                        tool_name TEXT NOT NULL,
                        input_json TEXT NOT NULL,
                        result_json TEXT NOT NULL,
                        success INTEGER NOT NULL,
                        error_message TEXT,
                        duration_ms INTEGER NOT NULL,
                        created_at TEXT NOT NULL
                    )""".trimIndent()
                )
                statement.executeUpdate(
                    """CREATE TABLE IF NOT EXISTS llm_calls (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        session_id TEXT NOT NULL,
                        provider TEXT NOT NULL,
                        model TEXT NOT NULL,
                        prompt_tokens INTEGER NOT NULL,
                        completion_tokens INTEGER NOT NULL,
                        total_tokens INTEGER NOT NULL,
                        success INTEGER NOT NULL,
                        error_message TEXT,
                        duration_ms INTEGER NOT NULL,
                        created_at TEXT NOT NULL
                    )""".trimIndent()
                )
            }
        }
    }

    override fun recordLlmCall(record: LlmCallRecord) {
        connection().use { connection ->
            connection.prepareStatement(
                """INSERT INTO llm_calls(
                    session_id, provider, model, prompt_tokens, completion_tokens, total_tokens,
                    success, error_message, duration_ms, created_at
                ) VALUES(?,?,?,?,?,?,?,?,?,?)""".trimIndent()
            ).use { statement ->
                statement.setString(1, record.sessionId)
                statement.setString(2, record.provider)
                statement.setString(3, record.model)
                statement.setInt(4, record.promptTokens)
                statement.setInt(5, record.completionTokens)
                statement.setInt(6, record.promptTokens + record.completionTokens)
                statement.setBoolean(7, record.success)
                statement.setString(8, record.errorMessage)
                statement.setLong(9, record.durationMs)
                statement.setString(10, record.createdAt.toString())
                statement.executeUpdate()
            }
        }
    }

    override fun recordToolInvocation(record: ToolInvocationRecord) {
        connection().use { connection ->
            connection.prepareStatement(
                """INSERT INTO tool_invocations(
                    session_id, tool_name, input_json, result_json, success,
                    error_message, duration_ms, created_at
                ) VALUES(?,?,?,?,?,?,?,?)""".trimIndent()
            ).use { statement ->
                statement.setString(1, record.sessionId)
                statement.setString(2, record.toolName)
                statement.setString(3, record.inputJson)
                statement.setString(4, record.resultJson)
                statement.setBoolean(5, record.success)
                statement.setString(6, record.errorMessage)
                statement.setLong(7, record.durationMs)
                statement.setString(8, record.createdAt.toString())
                statement.executeUpdate()
            }
        }
    }

    private fun connection(): Connection = DriverManager.getConnection(url)
}
