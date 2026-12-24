package com.example.pulselog.core.ai.testing

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Frequency
import com.example.pulselog.core.model.habit.Goal
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.Streak
import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.MoodScore
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Shared sample data for core:ai tests. */

/** Monday 30 Nov 2026, so the 7-day window is 24–30 Nov. Deliberately not "today". */
val TODAY: LocalDate = LocalDate.of(2026, 11, 30)
val FIXED_CLOCK: Clock = Clock.fixed(TODAY.atTime(9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
val WEEK = DateWindow(from = TODAY.minusDays(6), to = TODAY)

fun habit(
    id: String,
    title: String = id,
    category: HabitCategory = HabitCategory.HEALTH,
    createdAt: Instant = Instant.parse("2026-01-01T00:00:00Z"),
    archivedAt: Instant? = null
) = Habit(
    id = id,
    title = title,
    description = "",
    category = category,
    iconKey = "default",
    accentColor = 0,
    frequency = Frequency.Daily,
    goal = Goal(target = 1, unit = "times"),
    reminderMinuteOfDay = null,
    showOnWidget = true,
    sortOrder = 0,
    createdAt = createdAt,
    archivedAt = archivedAt,
    archiveNote = null
)

fun adherence(title: String, completed: Int, expected: Int = 7) =
    HabitAdherence(habit(id = title, title = title), completed, expected)

fun entry(daysAgo: Long, mood: MoodScore, content: String = "Entry $daysAgo") = JournalEntry(
    id = "e$daysAgo-${mood.value}",
    content = content,
    mood = mood,
    tags = emptyList(),
    createdAt = TODAY.minusDays(daysAgo).atTime(20, 0).toInstant(ZoneOffset.UTC),
    date = TODAY.minusDays(daysAgo)
)

fun input(
    adherence: List<HabitAdherence> = emptyList(),
    entries: List<JournalEntry> = emptyList(),
    streak: Streak = Streak(current = 0, longest = 0)
) = InsightInput(window = WEEK, adherence = adherence, entries = entries, streak = streak)

/** A realistic week used across tests. */
val SAMPLE_INPUT = input(
    adherence = listOf(adherence("Morning run", 6), adherence("Read 20 pages", 2), adherence("Meditate", 4)),
    entries = listOf(entry(5, MoodScore.LOW, "Skipped my run, felt sluggish."), entry(1, MoodScore.HIGH, "Great run!")),
    streak = Streak(current = 4, longest = 9)
)

const val VALID_REPLY = """SUMMARY: You kept Morning run going strongly while reading slipped.
TRENDS:
- Morning run was done on 6 of 7 days.
- Your mood rose from low to high.
ACTIONS:
- Read 10 pages right after your run.
- Journal on 3 days next week."""
