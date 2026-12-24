package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.WeeklyInsight
import java.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Generates the weekly insight with Gemini Nano, fully on-device, via the ML Kit GenAI Prompt API.
 *
 * Strict by design: it assumes the model is available and throws if inference fails or the reply
 * is unusable. Availability checks, timeouts and the fallback live in [AdaptiveInsightGenerator],
 * which is what the app should use.
 */
class MlKitInsightGenerator(
    private val engine: GenAiEngine,
    private val clock: Clock,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : InsightGenerator {

    override suspend fun generate(input: InsightInput): WeeklyInsight = withContext(dispatcher) {
        val reply = engine.generate(
            systemInstruction = WeeklyReflectionPrompt.SYSTEM_INSTRUCTION,
            prompt = WeeklyReflectionPrompt.build(InsightFacts(input))
        )
        val parsed = WeeklyReflectionPrompt.parse(reply) ?: throw UnusableModelOutputException(reply)

        WeeklyInsight(
            periodStart = input.window.from,
            periodEnd = input.window.to,
            summaryText = parsed.summary,
            keyTrends = parsed.trends,
            actionItems = parsed.actions,
            source = InsightSource.ON_DEVICE_AI,
            generatedAt = clock.instant()
        )
    }
}

/** The model replied, but without a summary, a trend or an action. */
class UnusableModelOutputException(reply: String) :
    IllegalStateException("Model reply could not be parsed (${reply.length} chars)")
