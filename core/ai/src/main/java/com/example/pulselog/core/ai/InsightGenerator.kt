package com.example.pulselog.core.ai

import com.example.pulselog.core.model.models.HabitWithProgress
import com.example.pulselog.core.model.models.JournalEntry
import com.example.pulselog.core.model.models.WeeklyInsight

/**
 * Common contract for generating weekly reflective insights from habit and journal data.
 */
interface InsightGenerator {
    suspend fun generateWeeklyInsight(
        habits: List<HabitWithProgress>,
        journalEntries: List<JournalEntry>
    ): WeeklyInsight
}
