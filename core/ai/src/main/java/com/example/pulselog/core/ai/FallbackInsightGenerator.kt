package com.example.pulselog.core.ai

import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.JournalEntry
import java.time.Instant
import java.time.LocalDate

/**
 * Deterministic rule-based fallback generator for devices lacking NPU hardware or offline Gemini Nano support.
 */
class FallbackInsightGenerator : InsightGenerator {

    override suspend fun generateWeeklyInsight(
        habits: List<HabitWithProgress>,
        journalEntries: List<JournalEntry>,
    ): WeeklyInsight {
        val now = LocalDate.now()
        val start = now.minusDays(7)

        val completedHabitsCount = habits.count { it.isCompleted }
        val topHabit = habits.maxByOrNull { it.streak.current }

        val summary = when {
            habits.isEmpty() -> "Start tracking your first habit to unlock personalized insights."
            completedHabitsCount > 0 ->
                "Great momentum today! You kept up with your habits including ${topHabit?.habit?.title ?: "your daily goals"}."
            else -> "Every new day is a fresh opportunity to build lasting consistency."
        }

        return WeeklyInsight(
            periodStart = start,
            periodEnd = now,
            summaryText = summary,
            keyTrends = listOfNotNull(topHabit?.habit?.title?.let { "Top streak: $it" }),
            actionItems = listOf("Consistency is the DNA of mastery."),
            source = InsightSource.FALLBACK,
            generatedAt = Instant.now(),
        )
    }
}
