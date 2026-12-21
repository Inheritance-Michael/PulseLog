package com.example.pulselog.core.ai

import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.JournalEntry
import java.time.LocalDate
import java.util.UUID

/**
 * Deterministic rule-based generator, used when Gemini Nano is unavailable (unsupported hardware,
 * model not downloaded yet, AICore error). Same input data and same week always give the same text.
 */
class FallbackInsightGenerator(
    private val clock: Clock = Clock.systemDefaultZone()
) : InsightGenerator {

    override suspend fun generateWeeklyInsight(
        habits: List<HabitWithProgress>,
        journalEntries: List<JournalEntry>
    ): WeeklyInsight {
        val now = LocalDate.now()
        val start = now.minusDays(7)

        val completedHabitsCount = habits.count { it.isCompleted }
        val topHabit = habits.maxByOrNull { it.streak.current }

        val summary = when {
            habits.isEmpty() -> "Start tracking your first habit to unlock personalized insights."
            completedHabitsCount > 0 -> "Great momentum today! You kept up with your habits including ${topHabit?.habit?.title ?: "your daily goals"}."
            else -> "Every new day is a fresh opportunity to build lasting consistency."
        }

        return WeeklyInsight(
            id = UUID.randomUUID().toString(),
            startDate = snapshot.startDate,
            endDate = snapshot.endDate,
            summaryText = summarize(snapshot),
            motivationalQuote = ReflectionQuotes.forWeek(snapshot.startDate),
            generatedByAi = false,
            topHabitName = snapshot.topStreakHabit?.habit?.title
        )
    }

    private fun summarize(snapshot: WeeklySnapshot): String {
        if (snapshot.isEmpty) {
            return "Start tracking your first habit or write a journal entry to unlock personalized insights."
        }

        return buildList {
            val total = snapshot.habits.size
            when {
                total == 0 -> Unit
                snapshot.completedToday == 0 ->
                    add("Nothing checked off yet today. One small win is enough to start.")
                snapshot.completedToday == total ->
                    add("You've completed all $total ${plural(total, "habit")} today. Great work!")
                else ->
                    add("You've completed ${snapshot.completedToday} of $total habits today.")
            }

            snapshot.topStreakHabit?.let {
                add("Your strongest streak is ${it.currentStreak} ${plural(it.currentStreak, "day")} of ${it.title}. Keep it going.")
            }

            val mood = snapshot.averageMood
            if (mood == null) {
                add("Try a quick journal entry to capture how your week feels.")
            } else {
                add(
                    "You journaled on ${snapshot.journaledDays} of the last ${WeeklySnapshot.WINDOW_DAYS} days, " +
                        "and your mood averaged ${mood.label}."
                )
                when (snapshot.moodTrend) {
                    MoodTrend.RISING -> add("Your mood has been lifting as the week went on.")
                    MoodTrend.FALLING -> add("Your mood dipped later in the week, so be gentle with yourself.")
                    MoodTrend.STEADY, MoodTrend.NOT_ENOUGH_DATA -> Unit
                }
            }
        }.joinToString(" ")
    }

    private fun plural(count: Int, word: String) = if (count == 1) word else "${word}s"
}

/** Fixed quote list for offline use; one quote per calendar week. */
internal object ReflectionQuotes {
    private val quotes = listOf(
        "Consistency is the DNA of mastery.",
        "Small daily steps add up to big changes.",
        "Progress, not perfection.",
        "Every check-in is a vote for the person you want to become.",
        "Rest is part of the routine, too.",
        "Show up today; momentum will handle tomorrow.",
        "A missed day is a pause, not a reset."
    )

    fun forWeek(weekStart: LocalDate): String =
        quotes[Math.floorMod(weekStart.toEpochDay(), quotes.size.toLong()).toInt()]
}
