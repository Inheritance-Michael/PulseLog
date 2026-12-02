package com.example.pulselog.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.pulselog.core.database.service.FrequencyType
import com.example.pulselog.core.model.service.HabitCategory

@Entity(tableName = "habits", indices = [Index("sort_order")])
data class HabitEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val category: HabitCategory,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "accent_color") val accentColor: Int,
    @ColumnInfo(name = "frequency_type") val frequencyType : FrequencyType,
    @ColumnInfo(name = "frequency_times") val frequencyTimes: Int,
    @ColumnInfo(name = "frequency_days_mask") val frequencyDaysMask: Int,
    @ColumnInfo(name = "goal_target") val goalTarget: Int,
    @ColumnInfo(name = "goal_unit") val goalUnit: String,
    @ColumnInfo(name = "reminder_minute") val reminderMinute: Int?,
    @ColumnInfo(name = "show_on_widget") val showOnWidget: Boolean,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "archived_at") val archivedAt: Long?,
    @ColumnInfo(name = "archived_note") val archivedNote: String?,
    @ColumnInfo(name = "deleted_at") val deleteAt: Long?,
)