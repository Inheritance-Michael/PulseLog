package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class ShouldRemind @Inject constructor(
    private val habits: HabitRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(habitId: String): Boolean {
        val habit = habits.getHabit(habitId) ?: return false
        val today = LocalDate.now(clock)
        return habit.archivedAt == null &&
                habit.reminderMinuteOfDay != null &&
                habit.frequency.isScheduledOn(today) &&
                !habits.isCompleted(habitId, today) // no reminder for something you already did
    }
}