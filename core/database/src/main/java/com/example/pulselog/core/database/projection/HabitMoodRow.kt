package com.example.pulselog.core.database.projection

import androidx.room.ColumnInfo

data class HabitMoodRow(
    @ColumnInfo(name = "habit_id") val habitId: String,
    val days: Int,
    @ColumnInfo(name = "avg_mood") val avgMood: Double,
    @ColumnInfo(name = "excellent_days") val excellentDays: Int,
)
