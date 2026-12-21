package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitLog
import com.example.pulselog.core.model.habit.HabitWithProgress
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
    suspend fun nextSortOrder(): Int
    suspend fun reorder(orderedIds: List<String>)
    fun observeArchivedCompletedDays(): Flow<Map<String, Set<LocalDate>>>
    fun observeLogs(habitId: String): Flow<List<HabitLog>>
    suspend fun isCompleted(habitId: String, date: LocalDate): Boolean
}