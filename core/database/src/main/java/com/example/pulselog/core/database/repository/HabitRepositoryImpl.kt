package com.example.pulselog.core.database.repository

import com.example.pulselog.core.model.models.Habit
import kotlinx.coroutines.flow.Flow

interface HabitRepositoryImpl {
    fun getHabitsStream(): Flow<List<Habit>>
    suspend fun getHabit(id: String): Habit?
    suspend fun upsertHabit(habit: Habit)
    suspend fun deleteHabit(habit: Habit)
    suspend fun toggleHabitCompletion(id: String)
}
