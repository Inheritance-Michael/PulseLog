package com.example.pulselog.core.model.models

data class HabitAdherence(
    val habit: Habit,
    val completedDays: Int,
    val expectedDays: Int
) {
    val rate: Float
        get() = if (expectedDays == 0) 0f else (completedDays.toFloat() / expectedDays).coerceIn(0f, 1f)
}