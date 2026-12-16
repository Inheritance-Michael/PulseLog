package com.example.pulselog.core.ai

import com.example.pulselog.core.model.Habit
import com.example.pulselog.core.model.JournalEntry
import com.example.pulselog.core.model.MoodScore
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * The slice of user data one weekly reflection is built from: all habits, plus journal
 * entries from the last [WINDOW_DAYS] days (today included). Shared by the AI prompt and the
 * rule-based fallback so both describe exactly the same week.
 */
internal data class WeeklySnapshot(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val habits: List<Habit>,
    /** Entries inside the window, oldest first. */
    val entries: List<JournalEntry>
) {
    val isEmpty: Boolean = habits.isEmpty() && entries.isEmpty()

    val completedToday: Int = habits.count { it.isCompletedToday }

    val topStreakHabit: Habit? = habits.filter { it.currentStreak > 0 }.maxByOrNull { it.currentStreak }

    val journaledDays: Int = entries.map { it.date }.distinct().size

    val averageMood: MoodScore? = entries
        .takeIf { it.isNotEmpty() }
        ?.map { it.moodScore.value }
        ?.average()
        ?.let { MoodScore.fromValue(it.roundToInt()) }

    val moodTrend: MoodTrend = computeTrend(entries)

    companion object {
        const val WINDOW_DAYS = 7L
        private const val TREND_THRESHOLD = 0.5

        fun from(habits: List<Habit>, entries: List<JournalEntry>, today: LocalDate): WeeklySnapshot {
            val start = today.minusDays(WINDOW_DAYS - 1)
            return WeeklySnapshot(
                startDate = start,
                endDate = today,
                habits = habits,
                entries = entries
                    .filter { !it.date.isBefore(start) && !it.date.isAfter(today) }
                    .sortedBy { it.date }
            )
        }

        /** Compares the average mood of the earlier half of the week with the later half. */
        private fun computeTrend(entries: List<JournalEntry>): MoodTrend {
            if (entries.size < 2) return MoodTrend.NOT_ENOUGH_DATA
            val half = entries.size / 2
            val earlier = entries.take(half).map { it.moodScore.value }.average()
            val later = entries.takeLast(half).map { it.moodScore.value }.average()
            return when {
                later - earlier >= TREND_THRESHOLD -> MoodTrend.RISING
                earlier - later >= TREND_THRESHOLD -> MoodTrend.FALLING
                else -> MoodTrend.STEADY
            }
        }
    }
}

internal enum class MoodTrend { RISING, FALLING, STEADY, NOT_ENOUGH_DATA }

internal val MoodScore.label: String
    get() = when (this) {
        MoodScore.VERY_LOW -> "very low"
        MoodScore.LOW -> "low"
        MoodScore.NEUTRAL -> "neutral"
        MoodScore.GOOD -> "good"
        MoodScore.GREAT -> "great"
    }
