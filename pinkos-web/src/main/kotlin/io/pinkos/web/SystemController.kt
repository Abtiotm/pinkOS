package io.pinkos.web

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class SystemController {
    @GetMapping("/health") fun health() = mapOf("status" to "UP")
    @GetMapping("/info") fun info() = mapOf("name" to "PinkOS", "version" to "0.1.0", "runtime" to "JDK 21")
}
