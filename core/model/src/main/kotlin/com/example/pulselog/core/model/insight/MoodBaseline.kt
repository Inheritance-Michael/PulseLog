package com.example.pulselog.core.model.insight

data class MoodBaseline(
    val days: Int,
    val excellentDays: Int,
    val averageMood: Double?
)
