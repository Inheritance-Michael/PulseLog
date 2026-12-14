package com.example.pulselog.platform

import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.insight.calculator.AdherenceCalculator
import java.time.Clock
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Deterministic on-device fallback bound until origin/feature/core-ai-genai is merged.
 */
class RuleBasedInsightGenerator @Inject constructor(
    private val clock: Clock,
) : InsightGenerator {
    override suspend fun generate(input: InsightInput): WeeklyInsight {
        val overallPct = (AdherenceCalculator.overallRate(input.adherence) * 100).roundToInt()
        val best = input.adherence.maxByOrNull { it.rate }
        val weakest = input.adherence.minByOrNull { it.rate }
        val avgMood = input.entries.map { it.mood.value }.takeIf { it.isNotEmpty() }?.average()

        val summary = buildString {
            append("You completed $overallPct% of scheduled check-ins across ${input.window.days} days")
            if (input.streak.current > 0) append(" with a ${input.streak.current}-day active streak")
            append(".")
            best?.let {
                append(" Strongest habit: ${it.habit.title} (${(it.rate * 100).roundToInt()}%).")
            }
            avgMood?.let {
                append(" Average mood across ${input.entries.size} journal entries: ${"%.1f".format(it)}/5.")
            }
        }

        val trends = buildList {
            add("Overall completion rate: $overallPct%")
            if (best != null) {
                add("${best.habit.title} led at ${(best.rate * 100).roundToInt()}%")
            }
            if (input.entries.isNotEmpty()) {
                add("${input.entries.size} micro-journal reflections recorded")
            }
        }

        val actions = buildList {
            if (weakest != null && weakest != best && weakest.rate < 0.7f) {
                add("Focus on ${weakest.habit.title} earlier in the day.")
            } else {
                add("Keep your current rhythm steady tomorrow.")
            }
            if (input.entries.size < 3) {
                add("Add a short mood reflection to sharpen correlation insights.")
            }
        }

        return WeeklyInsight(
            periodStart = input.window.from,
            periodEnd = input.window.to,
            summaryText = summary,
            keyTrends = trends,
            actionItems = actions,
            source = InsightSource.FALLBACK,
            generatedAt = clock.instant(),
        )
    }
}
