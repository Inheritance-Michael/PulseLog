package com.example.pulselog.core.model.insight.calculator

import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.HabitMoodStat
import com.example.pulselog.core.model.insight.MoodBaseline
import com.example.pulselog.core.model.insight.MoodCorrelation

object MoodCorrelationCalculator {
    const val MIN_SAMPLE_DAYS = 5 // never claim "1.8x" from two data points

    fun compute(
        adherence: List<HabitAdherence>,
        stats: List<HabitMoodStat>,
        baseline: MoodBaseline,
    ): List<MoodCorrelation> {
        val byHabit = stats.associateBy { it.habitId }
        val baseRate = if (baseline.days > 0) baseline.excellentDays.toDouble() / baseline.days else 0.0
        return adherence.mapNotNull { a ->
            val s = byHabit[a.habit.id]?.takeIf { it.days >= MIN_SAMPLE_DAYS } ?: return@mapNotNull null
            MoodCorrelation(
                habit = a.habit,
                completionRate = a.rate,
                averageMood = s.averageMood,
                sampleDays = s.days,
                excellentLift = if (baseRate > 0) (s.excellentDays.toDouble() / s.days) / baseRate else null,
            )
        }.sortedByDescending { it.averageMood }
    }
}
