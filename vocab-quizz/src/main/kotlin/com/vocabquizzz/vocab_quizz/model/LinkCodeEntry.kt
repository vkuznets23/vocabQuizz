package com.vocabquizzz.vocab_quizz.model

import java.time.Instant   

data class LinkCodeEntry(val webUserId: Long, val expiresAt: Instant)
