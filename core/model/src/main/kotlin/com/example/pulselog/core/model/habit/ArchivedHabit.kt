package com.example.pulselog.core.model.habit

import com.example.pulselog.core.model.common.DateWindow
import java.time.LocalDate

data class ArchivedHabit(
    val habit: Habit,                 // carries archivedAt + archiveNote
    val totalSessions: Int,
    val longestStreak: Int,
    val consistency: Float,           // over the habit's active life only
    val traceWindow: DateWindow,      // last 60 days before it was archived
    val traceDone: Set<LocalDate>,
) {
    fun matches(query: String): Boolean {
        val q = query.trim()
        return q.isEmpty() ||
                habit.title.contains(q, ignoreCase = true) ||
                habit.archiveNote?.contains(q, ignoreCase = true) == true
    }
}
