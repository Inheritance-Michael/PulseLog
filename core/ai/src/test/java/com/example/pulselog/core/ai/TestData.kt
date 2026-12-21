package com.example.pulselog.core.ai

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.ai.engine.ModelDownloadState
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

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

/** Deterministic stand-in for Gemini Nano (PRD: FakeGenAiEngine). */
class FakeGenAiEngine(
    var status: AiModelStatus = AiModelStatus.AVAILABLE,
    var reply: String = VALID_REPLY,
    var statusError: Exception? = null,
    var generateError: Throwable? = null,
    var generateDelayMs: Long = 0
) : GenAiEngine {
    var statusCalls = 0
        private set
    var generateCalls = 0
        private set
    var lastSystemInstruction: String? = null
        private set
    var lastPrompt: String? = null
        private set

    override suspend fun checkStatus(): AiModelStatus {
        statusCalls++
        statusError?.let { throw it }
        return status
    }

    override fun downloadModel(): Flow<ModelDownloadState> = emptyFlow()

    override suspend fun generate(systemInstruction: String, prompt: String): String {
        generateCalls++
        lastSystemInstruction = systemInstruction
        lastPrompt = prompt
        if (generateDelayMs > 0) delay(generateDelayMs)
        generateError?.let { throw it }
        return reply
    }
}
