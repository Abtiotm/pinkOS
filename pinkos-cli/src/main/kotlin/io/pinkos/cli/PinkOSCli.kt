package io.pinkos.cli

const val VERSION = "0.1.0"
fun main(args: Array<String>) {
    when {
        args.contains("--version") || args.contains("-V") -> println("PinkOS $VERSION")
        else -> println("PinkOS $VERSION — use --version or run the boot JAR")
    }
}
