package com.example.pulselog.core.database.projection

import androidx.room.ColumnInfo

data class DayCountRow(
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "completed_count") val completedCount: Int,
)
