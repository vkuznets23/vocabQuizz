package com.vocabquizzz.vocab_quizz.service.auth

import com.vocabquizzz.vocab_quizz.entity.User
import com.vocabquizzz.vocab_quizz.entity.UserQuizSettings
import com.vocabquizzz.vocab_quizz.model.auth.AuthConstraints
import com.vocabquizzz.vocab_quizz.repository.UserQuizSettingsRepository
import com.vocabquizzz.vocab_quizz.repository.UserRepository
import com.vocabquizzz.vocab_quizz.service.deck.DeckService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val settingsRepository: UserQuizSettingsRepository,
    private val deckService: DeckService,
    private val passwordEncoder: PasswordEncoder,
) {

    private fun normalizeEmail(raw: String): String {
        val email = raw.trim().lowercase()
        require(email.isNotBlank()) { "Email cannot be empty." }
        require(email.length <= AuthConstraints.MAX_EMAIL_LENGTH) {
            "Email cannot be longer than ${AuthConstraints.MAX_EMAIL_LENGTH} characters."
        }
        require(email.contains('@') && email.contains('.')) { "Invalid email." }
        return email
    }

    private fun validatePassword(raw: String) {
        require(raw.length >= AuthConstraints.MIN_PASSWORD_LENGTH) {
            "Password must be at least ${AuthConstraints.MIN_PASSWORD_LENGTH} characters."
        }
    }

  @Transactional
    fun register(rawEmail: String, rawPassword: String): User {
        val email = normalizeEmail(rawEmail)
        validatePassword(rawPassword)

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw IllegalArgumentException("Email already registered.")
        }

        val user = userRepository.save(
            User(
                email = email,
                passwordHash = passwordEncoder.encode(rawPassword),
                telegramUserId = null,
            )
        )

        settingsRepository.save(
            UserQuizSettings(user = userRepository.getReferenceById(user.id))
        )
        deckService.getOrCreateGeneral(user)

        return user
    }

    fun authenticate(rawEmail: String, rawPassword: String): User {
        val email = normalizeEmail(rawEmail)
        val user = userRepository.findByEmailIgnoreCase(email)
            ?: throw IllegalArgumentException("Invalid email or password.")

        val hash = user.passwordHash
            ?: throw IllegalArgumentException("Invalid email or password.")

        if (!passwordEncoder.matches(rawPassword, hash)) {
            throw IllegalArgumentException("Invalid email or password.")
        }

        return user
    }
}