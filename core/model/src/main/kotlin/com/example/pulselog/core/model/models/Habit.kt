package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.service.Frequency
import com.example.pulselog.core.model.service.HabitCategory
import java.time.Instant

/**
 * Domain model representing a habit to track.
 */

data class Habit(
    val id: String,
    val title: String,
    val description: String,
    val category: HabitCategory,
    val iconKey: String,
    val accentColor: Int,            // ARGB int; no Compose dependency needed
    val frequency: Frequency,
    val goal: Goal,
    val reminderMinuteOfDay: Int?,   // null = no reminder
    val showOnWidget: Boolean,
    val sortOrder: Int,
    val createdAt: Instant,
    val archivedAt: Instant?,
    val archiveNote: String?,
)
