package com.example.pulselog.core.domain.usecase.repository

import com.example.pulselog.core.model.models.Habit
import com.example.pulselog.core.model.models.HabitWithProgress
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow


interface HabitRepository {
    fun observeActiveHabits(): Flow<List<Habit>>
    fun observeArchivedHabits(): Flow<List<Habit>>
    fun observeToday(date: LocalDate): Flow<List<HabitWithProgress>>
    suspend fun getHabit(id: String): Habit?
    suspend fun saveHabit(habit: Habit)
    suspend fun setProgress(habitId: String, date: LocalDate, progress: Int)
    suspend fun toggleCompletion(habitId: String, date: LocalDate)
    suspend fun archive(id: String, note: String?)
    suspend fun restore(id: String)
    suspend fun delete(id: String)
}