package com.vocabquizzz.vocab_quizz.service.auth

import com.vocabquizzz.vocab_quizz.config.JwtProperties
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(
    private val jwtProperties: JwtProperties,
) {
    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(jwtProperties.secret.toByteArray(Charsets.UTF_8))
    }

    fun createToken(userId: Long): String {
        val now = System.currentTimeMillis()
        val expiry = Date(now + jwtProperties.expirationMs)

        return Jwts.builder()
            .subject(userId.toString())
            .issuedAt(Date(now))
            .expiration(expiry)
            .signWith(key)
            .compact()
    }

    fun parseUserId(token: String): Long {
        val subject =
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload
                .subject

        return subject.toLong()
    }
}