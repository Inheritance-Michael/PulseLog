package com.example.pulselog.core.database.projection

import androidx.room.ColumnInfo

data class HabitCountRow(
    @ColumnInfo(name = "habit_id") val habitId: String,
    @ColumnInfo(name = "completed_days") val completedDays: Int,
)
