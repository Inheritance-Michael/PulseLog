package com.example.pulselog.core.ai

import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.JournalEntry

/**
 * Common contract for generating weekly reflective insights from habit and journal data.
 */
interface InsightGenerator {
    suspend fun generateWeeklyInsight(
        habits: List<HabitWithProgress>,
        journalEntries: List<JournalEntry>
    ): WeeklyInsight
}
