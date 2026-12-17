package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.model.habit.Habit
import javax.inject.Inject

class GetHabit @Inject constructor(
    private val habits: HabitRepository,
) {
    suspend operator fun invoke(id: String): Habit? = habits.getHabit(id)
}
