package com.example.pulselog.core.model.journal

enum class MoodScore(val value: Int) {
    VERY_LOW(1),
    LOW(2),
    NEUTRAL(3),
    HIGH(4),
    VERY_HIGH(5);

    companion object {
        const val EXCELLENT_DAY_THRESHOLD = 4.5
        fun fromValue(value: Int): MoodScore = entries[value.coerceIn(1, 5) - 1]
    }
}
