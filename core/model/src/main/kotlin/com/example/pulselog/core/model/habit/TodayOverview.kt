package com.example.pulselog.core.model.habit

data class TodayOverview(
    val items: List<HabitWithProgress>,
    val summary: TodaySummary,
    val hasAnyHabits: Boolean = items.isNotEmpty(),
)
