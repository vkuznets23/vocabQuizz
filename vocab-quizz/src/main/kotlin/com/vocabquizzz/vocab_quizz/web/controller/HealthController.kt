package com.vocabquizzz.vocab_quizz.web.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import com.vocabquizzz.vocab_quizz.web.dto.HealthResponse

@RestController
@RequestMapping("/api")
class HealthController {

    @GetMapping("/health")
    fun health(): HealthResponse = HealthResponse()
}