package com.example.pulselog.core.model.models

// Raw SQL results
data class HabitMoodStat(
    val habitId: String,
    val days: Int,
    val averageMood: Double,
    val excellentDays: Int
)
