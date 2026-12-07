package com.example.pulselog.core.model.insight

import com.example.pulselog.core.model.habit.Habit

data class MoodCorrelation(
    val habit: Habit,
    val completionRate: Float,
    val averageMood: Double,
    val sampleDays: Int,
    val excellentLift: Double?, // the "1.8x more likely Excellent" number
)
