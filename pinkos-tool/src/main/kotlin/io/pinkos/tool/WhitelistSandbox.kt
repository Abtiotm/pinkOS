package io.pinkos.tool

import java.net.URI
import java.nio.file.Path

enum class ActionType { FILE_READ, FILE_WRITE, SHELL_COMMAND, HTTP_REQUEST }
data class SandboxAction(val type: ActionType, val target: String)
fun interface SandboxChecker { fun enforce(action: SandboxAction) }
class SandboxViolationException(message: String) : RuntimeException(message)

class WhitelistSandbox(
    allowedPaths: List<Path>,
    private val allowedCommands: Set<String>,
    private val allowedDomains: Set<String>
) : SandboxChecker {
    private val paths = allowedPaths.map { it.toAbsolutePath().normalize() }
    override fun enforce(action: SandboxAction) {
        when (action.type) {
            ActionType.FILE_READ, ActionType.FILE_WRITE -> {
                val target = Path.of(action.target).toAbsolutePath().normalize()
                if (paths.none(target::startsWith)) deny(action.target)
            }
            ActionType.SHELL_COMMAND -> {
                val command = action.target.trim().split(Regex("\\s+"), limit = 2).firstOrNull().orEmpty()
                if (command !in allowedCommands) deny(command)
            }
            ActionType.HTTP_REQUEST -> {
                val uri = runCatching { URI(action.target) }.getOrNull()
                val host = uri?.host?.lowercase()
                if (uri?.scheme !in setOf("http", "https") || host == null || allowedDomains.none { matchesDomain(host, it.lowercase()) }) {
                    deny(action.target)
                }
            }
        }
    }
    private fun matchesDomain(host: String, pattern: String): Boolean =
        host == pattern || (pattern.startsWith("*.") && host.endsWith(pattern.removePrefix("*")) && host != pattern.removePrefix("*."))

    private fun deny(target: String): Nothing = throw SandboxViolationException("Sandbox denied: $target")
}
