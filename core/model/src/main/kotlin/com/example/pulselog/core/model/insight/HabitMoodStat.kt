package com.example.pulselog.core.model.insight

// Raw SQL results
data class HabitMoodStat(
    val habitId: String,
    val days: Int,
    val averageMood: Double,
    val excellentDays: Int
)
