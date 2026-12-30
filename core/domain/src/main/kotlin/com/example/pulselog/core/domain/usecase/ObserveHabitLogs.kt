package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.model.habit.HabitLog
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveHabitLogs @Inject constructor(
    private val habits: HabitRepository,
) {
    operator fun invoke(habitId: String): Flow<List<HabitLog>> = habits.observeLogs(habitId)
}
