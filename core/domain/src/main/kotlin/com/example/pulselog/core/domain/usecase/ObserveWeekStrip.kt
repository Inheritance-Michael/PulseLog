package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.insight.ConsistencyCell
import com.example.pulselog.core.model.insight.calculator.ConsistencyCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

class ObserveWeekStrip @Inject constructor(
    private val habits: HabitRepository,
    private val insights: InsightsRepository,
    private val prefs: PreferencesRepository,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(anchor: LocalDate): Flow<List<ConsistencyCell>> =
        prefs.preferences.map { it.firstDayOfWeek }.distinctUntilChanged().flatMapLatest { first ->
            val start = anchor.with(TemporalAdjusters.previousOrSame(first))
            val window = DateWindow(start, start.plusDays(6))
            combine(habits.observeActiveHabits(), insights.observeDayCompletions(window)) { active, counts ->
                ConsistencyCalculator.build(window, active, counts, clock.zone)
            }
        }
}
