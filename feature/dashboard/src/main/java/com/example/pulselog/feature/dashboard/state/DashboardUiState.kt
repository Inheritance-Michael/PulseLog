package com.example.pulselog.feature.dashboard.state

import com.example.pulselog.core.model.Habit
import com.example.pulselog.core.model.WeeklyInsight

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    data class Success(
        val habits: List<Habit> = emptyList(),
        val completedCount: Int = 0,
        val totalCount: Int = 0,
        val streakSummary: String = "",
        val userName: String = "",
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val weeklyInsight: WeeklyInsight? = null
    ) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}
