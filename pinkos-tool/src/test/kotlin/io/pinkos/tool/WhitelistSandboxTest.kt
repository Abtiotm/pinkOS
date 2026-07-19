package io.pinkos.tool

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.nio.file.Path

class WhitelistSandboxTest {
    private val sandbox=WhitelistSandbox(listOf(Path.of(".")), setOf("git"), setOf("example.com","*.internal.test"))
    @Test fun `allows configured targets`() { sandbox.enforce(SandboxAction(ActionType.FILE_READ,"README.md")); sandbox.enforce(SandboxAction(ActionType.SHELL_COMMAND,"git status")); sandbox.enforce(SandboxAction(ActionType.HTTP_REQUEST,"https://api.internal.test/x")) }
    @Test fun `denies unlisted command`() { assertThrows(SandboxViolationException::class.java) { sandbox.enforce(SandboxAction(ActionType.SHELL_COMMAND,"rm -rf /")) } }
    @Test fun `denies non-http URL`() { assertThrows(SandboxViolationException::class.java) { sandbox.enforce(SandboxAction(ActionType.HTTP_REQUEST,"ftp://example.com/file")) } }
    @Test fun `wildcard does not match base domain`() { assertThrows(SandboxViolationException::class.java) { WhitelistSandbox(emptyList(), emptySet(), setOf("*.example.com")).enforce(SandboxAction(ActionType.HTTP_REQUEST,"https://example.com")) } }
}
