package com.example.pulselog.platform

import com.example.pulselog.core.domain.repository.ReminderScheduler
import com.example.pulselog.core.model.habit.Habit
import javax.inject.Inject

class NoOpReminderScheduler @Inject constructor() : ReminderScheduler {
    override fun schedule(habit: Habit) = Unit
    override fun cancel(habitId: String) = Unit
}
