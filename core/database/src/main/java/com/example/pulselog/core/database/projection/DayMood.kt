package com.example.pulselog.core.database.projection

import androidx.room.ColumnInfo

data class DayMood(
    @ColumnInfo("epoch_day") val epochDay: Long,
    val entryCount: Int,
    val avgMood: Double,
)
