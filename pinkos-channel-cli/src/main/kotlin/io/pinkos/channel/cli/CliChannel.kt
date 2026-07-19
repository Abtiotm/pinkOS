package io.pinkos.channel.cli

import io.pinkos.core.ReActLoop
import io.pinkos.core.Session

class CliChannel(private val loop: ReActLoop) { fun send(session: Session, message: String): String = loop.run(session, message) }
