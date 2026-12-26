package com.vocabquizzz.vocab_quizz.service

import org.springframework.stereotype.Service
import java.security.SecureRandom
import java.time.Instant
import java.time.temporal.ChronoUnit
import com.vocabquizzz.vocab_quizz.model.LinkCodeEntry
import java.util.concurrent.ConcurrentHashMap

@Service
class TelegramLinkCodeService {

    private val codeLength = 8
    private val codeExpirationMinutes = 10L
    private val codes = ConcurrentHashMap<String, LinkCodeEntry>()
    private val random = SecureRandom()

    fun linkCodeTtlSeconds(): Long = codeExpirationMinutes * 60

    fun createCode(webUserId: Long): String {
        codes.entries.removeIf { it.value.webUserId == webUserId } // remove old code if exists

        var code: String
        do {
            code = ByteArray(codeLength).also { random.nextBytes(it) }.toHexString()
        } while (codes.containsKey(code))

        codes[code] = LinkCodeEntry(webUserId, Instant.now().plus(linkCodeTtlSeconds(), ChronoUnit.SECONDS))
        return code
    }

    fun consume(code: String): Long? {
        val key = code.trim().lowercase()
        val entry = codes.remove(key) ?: return null
        if (Instant.now().isAfter(entry.expiresAt)) return null
        return entry.webUserId
    }
}