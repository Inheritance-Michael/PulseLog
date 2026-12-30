package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.WidgetRefresher
import javax.inject.Inject

class ReorderHabits @Inject constructor(
    private val habits: HabitRepository,
    private val widgetRefresher: WidgetRefresher,
) {
    suspend operator fun invoke(orderedIds: List<String>) {
        habits.reorder(orderedIds)
        widgetRefresher.refresh()
    }
}
