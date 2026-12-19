package com.example.pulselog.core.database.projection

import androidx.room.ColumnInfo

data class MoodBaselineRow(
    val days: Int,
    @ColumnInfo(name = "excellent_days") val excellentDays: Int,
    @ColumnInfo(name = "avg_mood") val avgMood: Double?,
)
