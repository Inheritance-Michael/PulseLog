package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.WeeklyInsight
import java.time.Clock

/**
 * Deterministic rule-based insight generator: pure Kotlin, no ML Kit. Used whenever on-device AI
 * is off, unavailable, slow or fails. Always returns a summary plus 2–3 trends and 2–3 actions,
 * and the same input always gives the same text.
 */
class FallbackInsightGenerator(
    private val clock: Clock
) : InsightGenerator {

    override suspend fun generate(input: InsightInput): WeeklyInsight {
        val facts = InsightFacts(input)
        return WeeklyInsight(
            periodStart = input.window.from,
            periodEnd = input.window.to,
            summaryText = summary(facts),
            keyTrends = trends(facts),
            actionItems = actions(facts),
            source = InsightSource.FALLBACK,
            generatedAt = clock.instant()
        )
    }

    private fun summary(f: InsightFacts): String {
        if (f.isEmpty) return "Not enough activity this week to spot patterns yet."
        return buildList {
            f.overallPercent?.let {
                add("You completed $it% of your planned check-ins this week (${f.completed} of ${f.expected}).")
            }
            if (f.streak.current >= 2) add("You're on a ${f.streak.current}-day streak.")
            f.averageMood?.let { add("Your mood averaged ${it.label}.") }
        }.joinToString(" ")
    }

    private fun trends(f: InsightFacts): List<String> {
        val trends = buildList {
            f.strongest?.let {
                add("${it.habit.title} was your most consistent habit: ${it.completedDays} of ${it.expectedDays} days.")
            }
            f.weakest?.let {
                add("${it.habit.title} was hardest to keep up: ${it.completedDays} of ${it.expectedDays} days.")
            }
            f.averageMood?.let { mood ->
                add(
                    when (f.moodTrend) {
                        MoodTrend.RISING -> "Your mood lifted over the week, averaging ${mood.label}."
                        MoodTrend.FALLING -> "Your mood dipped later in the week, averaging ${mood.label}."
                        MoodTrend.STEADY ->
                            "Your mood held steady around ${mood.label} across ${f.journaledDays} journal days."
                        MoodTrend.NOT_ENOUGH_DATA -> "Your mood was ${mood.label} on the day you journaled."
                    }
                )
            }
            when {
                f.streak.current > 0 -> add(
                    "Current streak: ${f.streak.current} ${plural(f.streak.current, "day")}; " +
                        "your best is ${f.streak.longest}."
                )
                f.streak.longest > 0 -> add("No active streak right now; your best is ${f.streak.longest} days.")
            }
        }
        val padding = listOf(
            if (f.journaledDays == 0) {
                "No journal entries were written this week."
            } else {
                "You journaled on ${f.journaledDays} of the last ${f.window.days} days."
            },
            if (f.adherence.isEmpty()) {
                "No habit check-ins were planned this week."
            } else {
                "You're tracking ${f.adherence.size} ${plural(f.adherence.size, "habit")} this week."
            }
        )
        return (trends + padding).take(MAX_ITEMS)
    }

    private fun actions(f: InsightFacts): List<String> {
        val focus = f.weakest ?: f.strongest?.takeIf { it.rate < 1f }
        val actions = buildList {
            focus?.let {
                add(
                    "Give ${it.habit.title} a fixed time each day to get it above " +
                        "${it.completedDays} of ${it.expectedDays} days."
                )
            }
            if (f.journaledDays < 3) add("Write a short journal entry on at least 3 days next week.")
            if (f.moodTrend == MoodTrend.FALLING) add("Plan one small thing you enjoy for the days your mood dips.")
            when {
                f.streak.current == 0 -> add("Log one habit today to start a new streak.")
                (f.overallRate ?: 0f) >= ROUTINE_WORKING_RATE -> add("Keep your current routine. It's working.")
                else -> add("Protect your ${f.streak.current}-day streak by logging before the evening.")
            }
        }
        val padding = listOf(
            "Pick one habit to focus on next week.",
            "Review your habits on Sunday and adjust any that feel too hard."
        )
        return (actions + padding).take(MAX_ITEMS)
    }

    private companion object {
        const val MAX_ITEMS = 3
        const val ROUTINE_WORKING_RATE = 0.8f
    }
}
