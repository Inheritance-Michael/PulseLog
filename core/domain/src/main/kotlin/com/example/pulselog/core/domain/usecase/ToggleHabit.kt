package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.WidgetRefresher
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class ToggleHabit @Inject constructor(
    private val habits: HabitRepository,
    private val widgetRefresher: WidgetRefresher,
    private val clock: Clock,
) {
    suspend operator fun invoke(habitId: String, data: LocalDate) {
        if (data.isAfter(LocalDate.now(clock))) return
        habits.toggleCompletion(habitId = habitId, date = data)
        widgetRefresher.refresh()
    }
}
