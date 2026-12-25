package com.vocabquizzz.vocab_quizz

import com.vocabquizzz.vocab_quizz.config.JwtProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(JwtProperties::class)
class VocabQuizzApplication

fun main(args: Array<String>) {
    runApplication<VocabQuizzApplication>(*args)
}