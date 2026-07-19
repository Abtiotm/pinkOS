package io.pinkos.boot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["io.pinkos"])
class PinkOSApplication
fun main(args: Array<String>) { runApplication<PinkOSApplication>(*args) }
