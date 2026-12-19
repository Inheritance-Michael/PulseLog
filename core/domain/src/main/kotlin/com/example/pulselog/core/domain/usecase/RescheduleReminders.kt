package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.ReminderScheduler
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class RescheduleReminders @Inject constructor(
    private val habits: HabitRepository, private val reminders: ReminderScheduler,
) {
    suspend operator fun invoke() = habits.observeActiveHabits().first().forEach { reminders.schedule(it) }
}