package com.example.pulselog.core.model.journal

object JournalRules {
    const val MAX_CONTENT_LENGTH = 240
    const val MAX_TAG_LENGTH = 24

    fun charCount(text: String): Int {
        return text.codePointCount(0, text.length)
    }

    fun validateContent(text: String): ContentError? {
        return when {
            text.isBlank() -> ContentError.BLANK
            charCount(text) > MAX_CONTENT_LENGTH -> ContentError.TOO_LONG
            else -> null
        }
    }

    fun normalizeTag(raw: String): String? {
        return raw.trim().removePrefix("#").lowercase()
            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
            .take(MAX_TAG_LENGTH)
            .ifEmpty { null }
    }
}
