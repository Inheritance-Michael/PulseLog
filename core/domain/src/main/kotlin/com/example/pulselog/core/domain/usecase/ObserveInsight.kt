package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.model.habit.StreakCalculator
import com.example.pulselog.core.model.insight.InsightRange
import com.example.pulselog.core.model.insight.InsightsOverview
import com.example.pulselog.core.model.insight.calculator.AdherenceCalculator
import com.example.pulselog.core.model.insight.calculator.ConsistencyCalculator
import com.example.pulselog.core.model.insight.calculator.MoodCorrelationCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class ObserveInsight @Inject constructor(
    private val habits: HabitRepository,
    private val insights: InsightsRepository,
    private val clock: Clock
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(range: InsightRange): Flow<InsightsOverview> {
       val zone = clock.zone
        val today = LocalDate.now(clock)

        return habits.observeActiveHabits().flatMapLatest { active ->
            val earliest = active.minOfOrNull { it.createdAt.atZone(zone).toLocalDate() }?: today
            val window = range.window(today,earliest)

            val progress = combine(
                insights.observeCompletedCounts(window),
                insights.observeDayCompletions(window),
                insights.observeTotalCompleted(),
            ){
                counts, dayCounts, total ->  Triple(counts, dayCounts, total)
            }

            val mood = combine(
                insights.observeAnyCompletedDays(),
                insights.observeHabitMoodStats(window),
                insights.observeMoodBaseline(window)
            ) { anyDays, stats, baseline ->
                Triple(anyDays, stats, baseline)
            }

            combine(progress, mood) { (counts, dayCounts, total), (anyDays, stats, baseline) ->
                val adherence = AdherenceCalculator.compute(active, counts, window, zone)
                InsightsOverview(
                    range = range,
                    window = window,
                    overallRate = AdherenceCalculator.overallRate(adherence),
                    streak = StreakCalculator.compute(anyDays, today),
                    totalLogs = total,
                    adherence = adherence,
                    consistency = ConsistencyCalculator.build(window, active, dayCounts, zone),
                    correlations = MoodCorrelationCalculator.compute(adherence, stats, baseline),
                )
            }
        }
    }
}