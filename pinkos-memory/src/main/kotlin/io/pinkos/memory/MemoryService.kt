package io.pinkos.memory

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption

interface MemoryService { fun load(): String; fun save(content: String); fun recall(keyword: String): List<String> }
class MarkdownMemoryService(private val file: Path) : MemoryService {
    override fun load(): String = runCatching { Files.readString(file) }.getOrElse {
        if (it is java.nio.file.NoSuchFileException) "" else throw it
    }
    override fun save(content: String) { Files.createDirectories(file.parent); Files.writeString(file, "\n- $content", StandardOpenOption.CREATE, StandardOpenOption.APPEND) }
    override fun recall(keyword: String): List<String> = load().lineSequence().filter { it.contains(keyword, ignoreCase = true) }.toList()
}
