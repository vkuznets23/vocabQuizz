package com.vocabquizzz.vocab_quizz.web.controller

import com.vocabquizzz.vocab_quizz.repository.UserRepository
import com.vocabquizzz.vocab_quizz.service.auth.AuthService
import com.vocabquizzz.vocab_quizz.service.auth.JwtService
import com.vocabquizzz.vocab_quizz.web.dto.AuthResponse
import com.vocabquizzz.vocab_quizz.web.dto.LoginRequest
import com.vocabquizzz.vocab_quizz.web.dto.RegisterRequest
import com.vocabquizzz.vocab_quizz.web.dto.UserResponse
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService,
    private val jwtService: JwtService,
    private val userRepository: UserRepository,
) {
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@RequestBody request: RegisterRequest): AuthResponse {
        require(request.password == request.confirmPassword) {
            throw IllegalArgumentException("Passwords do not match.")
        }
        val user = authService.register(request.email, request.password)
        return AuthResponse(token = jwtService.createToken(user.id))
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): AuthResponse {
        val user = authService.authenticate(request.email, request.password)
        return AuthResponse(token = jwtService.createToken(user.id))
    }

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal userId: Long): UserResponse {
        val user =
            userRepository.findById(userId).orElseThrow {
                IllegalArgumentException("User not found")
            }
        return UserResponse(
            id = user.id,
            email = user.email,
            telegramLinked = user.telegramUserId != null,
        )
    }
}