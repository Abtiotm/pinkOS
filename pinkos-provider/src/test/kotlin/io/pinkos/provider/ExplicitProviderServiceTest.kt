package io.pinkos.provider

import io.pinkos.core.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ExplicitProviderServiceTest {
    @Test fun `routes by explicit provider name`() { val service=ExplicitProviderService(mapOf("local" to ChatModelAdapter { _,_,_ -> ModelReply("ok") })); assertEquals("ok",service.generate(Profile("a","local","m"), emptyList(), emptyList()).content) }
    @Test fun `rejects unknown provider`() { assertThrows(IllegalArgumentException::class.java) { ExplicitProviderService(emptyMap()).generate(Profile("a","missing","m"), emptyList(), emptyList()) } }
}
