package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.WidgetRefresher
import com.example.pulselog.core.domain.usecase.util.LogHabitResult
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class LogHabit @Inject constructor(
    private val habits: HabitRepository,
    private val widgetRefresher: WidgetRefresher,
    private val clock: Clock,
) {
    suspend operator fun invoke(habitId: String): LogHabitResult {
        val habit = habits.getHabit(habitId)
        if (habit == null || habit.archivedAt != null) return LogHabitResult.NotFound

        val today = LocalDate.now(clock)
        if (habits.isCompleted(habitId, today)) return LogHabitResult.AlreadyDone

        habits.setProgress(habitId, today, habit.goal.target) // full goal = completed
        widgetRefresher.refresh()
        return LogHabitResult.Logged
    }
}