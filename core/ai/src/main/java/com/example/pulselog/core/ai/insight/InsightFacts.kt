package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.calculator.AdherenceCalculator
import com.example.pulselog.core.model.journal.MoodScore
import kotlin.math.roundToInt

/**
 * Numbers derived once from an [InsightInput], shared by the rule-based fallback and the AI
 * prompt so both describe exactly the same week.
 */
internal class InsightFacts(input: InsightInput) {

    val window = input.window
    val streak = input.streak

    /** Habits that were expected at least once this week, most consistent first. */
    val adherence: List<HabitAdherence> = input.adherence
        .filter { it.expectedDays > 0 }
        .sortedWith(compareByDescending<HabitAdherence> { it.rate }.thenBy { it.habit.title })

    val completed: Int = adherence.sumOf { minOf(it.completedDays, it.expectedDays) }
    val expected: Int = adherence.sumOf { it.expectedDays }
    val overallRate: Float? = if (expected == 0) null else AdherenceCalculator.overallRate(adherence)
    val overallPercent: Int? = overallRate?.let { (it * 100).roundToInt() }

    val strongest: HabitAdherence? = adherence.firstOrNull()

    /** The least consistent habit, only when it differs from [strongest] and wasn't perfect. */
    val weakest: HabitAdherence? = adherence.lastOrNull()?.takeIf { it !== strongest && it.rate < 1f }

    val entries = input.entries.sortedWith(compareBy({ it.date }, { it.createdAt }))
    val journaledDays: Int = entries.map { it.date }.distinct().size

    val averageMood: MoodScore? = entries
        .takeIf { it.isNotEmpty() }
        ?.map { it.mood.value }
        ?.average()
        ?.let { MoodScore.fromValue(it.roundToInt()) }

    val moodTrend: MoodTrend = computeTrend()

    val isEmpty: Boolean = adherence.isEmpty() && entries.isEmpty()

    /** Compares the average mood of the earlier half of the week's entries with the later half. */
    private fun computeTrend(): MoodTrend {
        if (entries.size < 2) return MoodTrend.NOT_ENOUGH_DATA
        val half = entries.size / 2
        val earlier = entries.take(half).map { it.mood.value }.average()
        val later = entries.takeLast(half).map { it.mood.value }.average()
        return when {
            later - earlier >= TREND_THRESHOLD -> MoodTrend.RISING
            earlier - later >= TREND_THRESHOLD -> MoodTrend.FALLING
            else -> MoodTrend.STEADY
        }
    }

    private companion object {
        const val TREND_THRESHOLD = 0.5
    }
}

internal enum class MoodTrend { RISING, FALLING, STEADY, NOT_ENOUGH_DATA }

internal val MoodScore.label: String
    get() = when (this) {
        MoodScore.VERY_LOW -> "very low"
        MoodScore.LOW -> "low"
        MoodScore.NEUTRAL -> "neutral"
        MoodScore.HIGH -> "good"
        MoodScore.VERY_HIGH -> "great"
    }

internal fun plural(count: Int, word: String) = if (count == 1) word else "${word}s"
