package com.example.pulselog.core.database.projection

import androidx.room.ColumnInfo

data class CompletedDay(
    @ColumnInfo(name = "habit_id") val habitId: String,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
)
