package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import jdk.internal.org.jline.utils.Colors.h
import javax.inject.Inject
import java.time.Clock
import java.time.LocalDate

class ToggleHabit @Inject constructor(
    private val habits: HabitRepository,
    private val clock: Clock
) {
    suspend operator fun invoke(habitId: String, data: LocalDate){
        if (data.isAfter(LocalDate.now(clock))) return
        habits.toggleCompletion(habitId = habitId, date = data)
    }
}