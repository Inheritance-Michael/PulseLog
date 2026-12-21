package com.example.pulselog.core.ai

import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.JournalEntry
import java.time.LocalDate
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Weekly reflection generator that runs Gemini Nano on-device through ML Kit GenAI (AICore).
 *
 * Flow (PRD, Feature 3):
 * 1. Check model availability.
 * 2. AVAILABLE: run inference and parse the reply. The insight has `generatedByAi = true`.
 * 3. Anything else (DOWNLOADABLE, DOWNLOADING, UNAVAILABLE, an error, or an unusable reply):
 *    delegate to [fallbackGenerator]. This never throws, except for coroutine cancellation.
 *
 * This class never starts a model download; a caller that wants Gemini Nano on a DOWNLOADABLE
 * device should collect [GenAiEngine.downloadModel] itself.
 */
class MlKitInsightGenerator(
    private val engine: GenAiEngine = MlKitGenAiEngine(),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val fallbackGenerator: InsightGenerator = FallbackInsightGenerator(clock),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : InsightGenerator {

    override suspend fun generateWeeklyInsight(
        habits: List<HabitWithProgress>,
        journalEntries: List<JournalEntry>
    ): WeeklyInsight {
        return try {
            // Placeholder: When ML Kit GenAI client is initialized and model is downloaded on-device,
            // construct the weekly prompt and stream/generate the reflection.
            val now = LocalDate.now()
            val start = now.minusDays(7)
            val topHabit = habits.maxByOrNull { it.streak.current }?.habit?.title

        // Nothing to reflect on: skip inference instead of letting the model invent a week.
        val reflection = if (snapshot.isEmpty) null else generateWithModel(snapshot)

        reflection?.let {
            WeeklyInsight(
                id = UUID.randomUUID().toString(),
                startDate = snapshot.startDate,
                endDate = snapshot.endDate,
                summaryText = it.summary,
                motivationalQuote = it.quote ?: ReflectionQuotes.forWeek(snapshot.startDate),
                generatedByAi = true,
                topHabitName = snapshot.topStreakHabit?.title
            )
        } ?: fallbackGenerator.generateWeeklyInsight(habits, journalEntries)
    }

    /** Returns null whenever the on-device model can't give a usable answer. */
    private suspend fun generateWithModel(snapshot: WeeklySnapshot): ParsedReflection? = try {
        if (engine.checkStatus() == AiModelStatus.AVAILABLE) {
            val reply = engine.generate(
                systemInstruction = WeeklyReflectionPrompt.SYSTEM_INSTRUCTION,
                prompt = WeeklyReflectionPrompt.build(snapshot)
            )
            WeeklyReflectionPrompt.parse(reply)
        } else {
            null
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // AICore errors (GenAiException), unsupported devices, etc. all degrade to the fallback.
        null
    }
}
