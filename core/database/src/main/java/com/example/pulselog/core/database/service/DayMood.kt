package com.example.pulselog.core.database.service

import androidx.room.ColumnInfo

data class DayMood(
    @ColumnInfo("epoch_day") val epochDay: Long,
    val entryCount: Int,
    val avgMood: Double,
)
