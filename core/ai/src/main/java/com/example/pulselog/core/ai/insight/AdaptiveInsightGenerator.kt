package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.WeeklyInsight
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The [InsightGenerator] the app uses (bound in Hilt).
 *
 * Uses on-device AI only when the user's `aiReflectionsEnabled` setting is on **and** Gemini Nano
 * is AVAILABLE. Otherwise, and on any error, timeout or empty output, it returns the rule-based
 * fallback, so the UI never fails because of AI. Only coroutine cancellation is propagated.
 *
 * It never starts a model download; the Insights screen can do that through [GenAiEngine.downloadModel].
 */
class AdaptiveInsightGenerator(
    private val preferences: PreferencesRepository,
    private val engine: GenAiEngine,
    private val aiGenerator: InsightGenerator,
    private val fallbackGenerator: InsightGenerator,
    private val timeout: Duration = DEFAULT_TIMEOUT
) : InsightGenerator {

    override suspend fun generate(input: InsightInput): WeeklyInsight =
        generateOnDevice(input) ?: fallbackGenerator.generate(input)

    /** Returns null whenever the on-device path shouldn't or couldn't produce an insight. */
    private suspend fun generateOnDevice(input: InsightInput): WeeklyInsight? {
        // Nothing to reflect on: don't let the model invent a week.
        if (input.adherence.isEmpty() && input.entries.isEmpty()) return null
        return try {
            if (!preferences.preferences.first().aiReflectionsEnabled) return null
            // The status check is inside the timeout too: AICore can be slow to answer when busy.
            withTimeoutOrNull(timeout) {
                if (engine.checkStatus() == AiModelStatus.AVAILABLE) aiGenerator.generate(input) else null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // AICore errors (GenAiException), unusable output, preference read errors: all fall back.
            null
        }
    }

    companion object {
        /** Generous enough for a cold Gemini Nano start; the UI shows a generating state meanwhile. */
        val DEFAULT_TIMEOUT: Duration = 20.seconds
    }
}
