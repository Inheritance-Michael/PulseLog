package com.example.pulselog.core.model.insight

enum class HeatLevel {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    FULL;

    companion object {
        fun of(completed: Int, scheduled: Int): HeatLevel {
            if (completed <= 0) return NONE
            if (scheduled <= 0) return FULL
            val ratio = completed.toFloat() / scheduled
            return when {
                ratio >= 1f -> FULL
                ratio >= 0.67f -> HIGH
                ratio >= 0.34f -> MEDIUM
                else -> LOW
            }
        }
    }
}
