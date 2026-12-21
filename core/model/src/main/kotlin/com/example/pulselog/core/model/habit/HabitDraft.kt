package com.example.pulselog.core.model.habit

data class HabitDraft(
    val id: String?, // null = creating a new habit
    val title: String,
    val description: String,
    val category: HabitCategory,
    val iconKey: String,
    val accentColor: Int,
    val frequency: Frequency,
    val goal: Goal,
    val reminderMinuteOfDay: Int?,
    val showOnWidget: Boolean,
)
