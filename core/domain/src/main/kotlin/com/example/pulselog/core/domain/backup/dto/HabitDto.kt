package com.example.pulselog.core.domain.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class HabitDto(
    val id: String, val title: String, val description: String, val category: String, val icon: String,
    val accentColor: Int, val frequency: String, val timesPerWeek: Int?, val days: List<String>?,
    val goalTarget: Int, val goalUnit: String, val reminderMinute: Int?, val showOnWidget: Boolean,
    val sortOrder: Int, val createdAt: String, val archivedAt: String?, val archiveNote: String?,
)
