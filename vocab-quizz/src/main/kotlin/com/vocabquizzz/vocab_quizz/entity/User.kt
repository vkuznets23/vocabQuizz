package com.vocabquizzz.vocab_quizz.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "users")
class User(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "telegram_user_id", nullable = true, unique = true)
    var telegramUserId: Long? = null,

    @Column(name = "created_at", insertable = false, updatable = false)
    val createdAt: LocalDateTime? = null,

    @Column(name = "email", nullable = true, unique = false, length = 255)
    var email: String? = null,

    @Column(name = "password_hash", nullable = true, length = 255)
    var passwordHash: String? = null
)