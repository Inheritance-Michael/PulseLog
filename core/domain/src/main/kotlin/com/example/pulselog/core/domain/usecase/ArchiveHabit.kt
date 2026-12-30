package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.ReminderScheduler
import com.example.pulselog.core.domain.repository.WidgetRefresher
import javax.inject.Inject

class ArchiveHabit @Inject constructor(
    private val habits: HabitRepository,
    private val reminders: ReminderScheduler,
    private val widgetRefresher: WidgetRefresher,
) {
    suspend operator fun invoke(id: String, note: String?) {
        habits.archive(id, note?.trim()?.ifEmpty { null })
        reminders.cancel(id)
        widgetRefresher.refresh()
    }
}