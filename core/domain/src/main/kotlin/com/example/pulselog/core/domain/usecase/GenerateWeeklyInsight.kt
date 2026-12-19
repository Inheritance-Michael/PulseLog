package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.domain.usecase.util.GenerateInsightResult
import com.example.pulselog.core.model.habit.StreakCalculator
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.InsightRange
import com.example.pulselog.core.model.insight.InsightRules
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.insight.calculator.AdherenceCalculator
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class GenerateWeeklyInsight @Inject constructor(
    private val habits: HabitRepository,
    private val journal: JournalRepository,
    private val insights: InsightsRepository,
    private val generator: InsightGenerator,
    private val clock: Clock,
) {
    suspend operator fun invoke(): GenerateInsightResult {
        val today = LocalDate.now(clock)
        val window = InsightRange.LAST_7_DAYS.window(today, today)
        val anyDays = insights.observeAnyCompletedDays().first()

        if (anyDays.size < InsightRules.MIN_DAYS_FOR_INSIGHT) {
            return GenerateInsightResult.NotEnoughData(anyDays.size, InsightRules.MIN_DAYS_FOR_INSIGHT)
        }
        val active = habits.observeActiveHabits().first() // first() = one-shot read of a Flow
        val counts = insights.observeCompletedCounts(window).first()
        val input = InsightInput(
            window = window,
            adherence = AdherenceCalculator.compute(active, counts, window, clock.zone),
            entries = journal.getEntries(window),
            streak = StreakCalculator.compute(insights.observeAnyCompletedDays().first(), today),
        )
        val insight = generator.generate(input)
        insights.saveInsight(insight)
        return GenerateInsightResult.Generated(insight)
    }
}