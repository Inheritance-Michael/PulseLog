package com.example.pulselog.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habit_id", "epoch_day"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("epoch_day")]
)
data class HabitLogEntity(
    @ColumnInfo(name = "habit_id") val habitId: String,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    val progress: Int,
    val completed: Boolean,
    @ColumnInfo(name = "logged_at") val loggedAt: Long,
)