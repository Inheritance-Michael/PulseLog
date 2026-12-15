package com.example.pulselog.core.model.perferences

object ProfileRules {
    const val MAX_NAME_LENGTH = 24

    fun normalizeName(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").take(MAX_NAME_LENGTH)
}
