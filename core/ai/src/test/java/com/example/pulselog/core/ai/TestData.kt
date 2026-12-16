package com.example.pulselog.core.ai

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.ai.engine.ModelDownloadState
import com.example.pulselog.core.model.Habit
import com.example.pulselog.core.model.JournalEntry
import com.example.pulselog.core.model.MoodScore
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Wednesday 16 Dec 2026, so the 7-day window is 10–16 Dec. */
val TODAY: LocalDate = LocalDate.of(2026, 12, 16)
val FIXED_CLOCK: Clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

fun habit(
    title: String,
    streak: Int = 0,
    done: Boolean = false
) = Habit(id = title, title = title, currentStreak = streak, bestStreak = streak, isCompletedToday = done)

fun entry(daysAgo: Long, mood: MoodScore, text: String = "Entry $daysAgo") =
    JournalEntry(id = "e$daysAgo", date = TODAY.minusDays(daysAgo), moodScore = mood, reflection = text)

/** Deterministic stand-in for Gemini Nano (PRD: FakeGenAiEngine). */
class FakeGenAiEngine(
    var status: AiModelStatus = AiModelStatus.AVAILABLE,
    var reply: String = "SUMMARY: You stayed consistent this week.\nQUOTE: Keep showing up.",
    var statusError: Exception? = null,
    var generateError: Throwable? = null
) : GenAiEngine {
    var generateCalls = 0
        private set
    var lastPrompt: String? = null
        private set

    override suspend fun checkStatus(): AiModelStatus {
        statusError?.let { throw it }
        return status
    }

    override fun downloadModel(): Flow<ModelDownloadState> = emptyFlow()

    override suspend fun generate(systemInstruction: String, prompt: String): String {
        generateCalls++
        lastPrompt = prompt
        generateError?.let { throw it }
        return reply
    }
}
