package com.example.pulselog.feature.dashboard.event

import com.example.pulselog.core.model.habit.HabitCategory
import java.time.LocalDate

sealed interface DashboardEvent {
    data class SelectDate(val date: LocalDate) : DashboardEvent
    data class SelectCategory(val category: HabitCategory?) : DashboardEvent
    data class ToggleHabit(val habitId: String) : DashboardEvent
}