package com.example.pulselog.ui.archive

import com.example.pulselog.core.model.habit.ArchivedHabit
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.HabitLog

sealed interface ArchiveUiState {
    data object Loading : ArchiveUiState
    data object Error : ArchiveUiState
    data class Success(
        val items: List<ArchivedHabit> = emptyList(),
        val totalArchived: Int = 0,
        val totalCheckIns: Int = 0,
        val query: String = "",
        val selectedCategory: HabitCategory? = null,
        val categories: List<HabitCategory> = emptyList(),
        val logsSheetHabitTitle: String? = null,
        val logs: List<HabitLog> = emptyList(),
    ) : ArchiveUiState
}

sealed interface ArchiveEvent {
    data class QueryChanged(val query: String) : ArchiveEvent
    data class CategorySelected(val category: HabitCategory?) : ArchiveEvent
    data class Restore(val habitId: String) : ArchiveEvent
    data class Delete(val habitId: String) : ArchiveEvent
    data class OpenLogs(val habitId: String, val title: String) : ArchiveEvent
    data object CloseLogs : ArchiveEvent
    data object CompactDb : ArchiveEvent
}

sealed interface ArchiveEffect {
    data class Message(val text: String) : ArchiveEffect
}
