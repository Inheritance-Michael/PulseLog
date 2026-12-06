package com.example.pulselog.core.model.models

data class MoodBaseline(
    val days: Int,
    val excellentDays: Int,
    val averageMood: Double?
)