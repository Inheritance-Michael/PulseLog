package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.habit.StreakCalculator
import com.example.pulselog.core.model.habit.TodaySummary
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class WidgetState(
    val habits: List<HabitWithProgress>,
    val summary: TodaySummary,
    val hasAnyWidgetHabits: Boolean,
    val streakDays: Int = 0,
    val dateLabel: String = "",
)

class GetWidgetState @Inject constructor(
    private val habits: HabitRepository,
    private val insights: InsightsRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(): WidgetState {
        val today = LocalDate.now(clock)
        val allToday = habits.observeToday(today).first()
        val anyDays = insights.observeAnyCompletedDays().first()
        val widgetHabits = allToday.filter {
            it.habit.showOnWidget && it.habit.frequency.isScheduledOn(today)
        }
        val sorted = widgetHabits.sortedWith(
            compareBy<HabitWithProgress> { it.isCompleted }.thenBy { it.habit.sortOrder },
        )
        return WidgetState(
            habits = sorted,
            summary = TodaySummary(
                done = widgetHabits.count { it.isCompleted },
                total = widgetHabits.size,
            ),
            hasAnyWidgetHabits = allToday.any { it.habit.showOnWidget },
            streakDays = StreakCalculator.compute(anyDays, today).current,
            dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())),
        )
    }
}
