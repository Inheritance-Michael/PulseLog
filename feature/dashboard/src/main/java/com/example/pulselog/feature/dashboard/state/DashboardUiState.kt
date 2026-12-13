package com.example.pulselog.feature.dashboard.state

import com.example.pulselog.core.model.common.DashboardHeader
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.habit.TodaySummary
import com.example.pulselog.core.model.insight.ConsistencyCell
import com.example.pulselog.core.model.insight.WeeklyInsight
import java.time.LocalDate

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data object Error : DashboardUiState
    data class Success(
        val today: LocalDate,
        val selectedDate: LocalDate,
        val weekStrip: List<ConsistencyCell>,
        val header: DashboardHeader,
        val summary: TodaySummary,
        val habits: List<HabitWithProgress>,
        val categories: List<HabitCategory>,   // chips shown (only categories that exist today)
        val selectedCategory: HabitCategory?,  // null = All
        val latestInsight: WeeklyInsight?,
    ) : DashboardUiState
}
