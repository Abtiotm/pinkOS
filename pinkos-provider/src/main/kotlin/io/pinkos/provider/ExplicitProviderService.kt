package io.pinkos.provider

import io.pinkos.core.*

fun interface ChatModelAdapter { fun call(model: String, messages: List<Message>, tools: List<OryxTool>): ModelReply }

class ExplicitProviderService(private val providers: Map<String, ChatModelAdapter>) : ProviderService {
    override fun generate(profile: Profile, messages: List<Message>, tools: List<OryxTool>): ModelReply =
        requireNotNull(providers[profile.provider]) { "Unknown provider: ${profile.provider}" }.call(profile.model, messages, tools)
}
