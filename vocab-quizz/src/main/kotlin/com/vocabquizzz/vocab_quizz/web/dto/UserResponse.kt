package com.vocabquizzz.vocab_quizz.web.dto

data class UserResponse(
    val id: Long,
    val email: String?,
    val telegramLinked: Boolean,
)