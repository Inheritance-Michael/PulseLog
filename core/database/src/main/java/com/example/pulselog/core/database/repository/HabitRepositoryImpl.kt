package com.example.pulselog.core.database.repository

import androidx.room.withTransaction
import com.example.pulselog.core.database.PulseLogDatabase
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.entity.HabitLogEntity
import com.example.pulselog.core.database.mapper.toDomain
import com.example.pulselog.core.database.mapper.toEntity
import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitLog
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.habit.StreakCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class HabitRepositoryImpl @Inject constructor(
    private val db: PulseLogDatabase,
    private val habitDao: HabitDao,
    private val logDao: HabitLogDao,
) : HabitRepository {

    override fun observeActiveHabits(): Flow<List<Habit>> {
        return habitDao.observeActive().map { list -> list.map { it.toDomain() } }
    }

    override fun observeArchivedHabits() =
        habitDao.observeArchived().map { list -> list.map { it.toDomain() } }

    override fun observeToday(date: LocalDate): Flow<List<HabitWithProgress>> =
        combine(
            habitDao.observeActive(),
            logDao.observeLogsForDay(date.toEpochDay()),
            logDao.observeCompletedDays(),
        ) { habits, todayLogs, completed ->
            val logByHabit = todayLogs.associateBy { it.habitId }
            val daysByHabit = completed.groupBy({ it.habitId }, { LocalDate.ofEpochDay(it.epochDay) })
            habits.map { entity ->
                val habit = entity.toDomain()
                val log = logByHabit[habit.id]
                HabitWithProgress(
                    habit = habit,
                    progress = log?.progress ?: 0,
                    isCompleted = log?.completed == true,
                    streak = StreakCalculator.compute(
                        completed = daysByHabit[habit.id].orEmpty().toSet(),
                        today = date,
                        isScheduled = habit.frequency::isScheduledOn,
                    ),
                )
            }
        }

    override suspend fun getHabit(id: String) = habitDao.getById(id)?.toDomain()

    override suspend fun saveHabit(habit: Habit) = habitDao.upsert(habit.toEntity())

    override suspend fun setProgress(habitId: String, date: LocalDate, progress: Int) {
        db.withTransaction {
            val habit = habitDao.getById(habitId) ?: return@withTransaction
            val day = date.toEpochDay()
            val clamped = progress.coerceIn(0, habit.goalTarget)
            if (clamped == 0) logDao.deleteLog(habitId, day)
            else logDao.upsert(
                HabitLogEntity(
                    habitId,
                    day,
                    clamped,
                    clamped >= habit.goalTarget,
                    System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun toggleCompletion(habitId: String, date: LocalDate) {
        db.withTransaction {
            val habit = habitDao.getById(habitId) ?: return@withTransaction
            val day = date.toEpochDay()
            if (logDao.getLog(habitId, day)?.completed == true) {
                logDao.deleteLog(habitId, day)
            } else {
                logDao.upsert(HabitLogEntity(habitId, day, habit.goalTarget, true, System.currentTimeMillis()))
            }
        }
    }

    override suspend fun archive(id: String, note: String?) =
        habitDao.archive(id, System.currentTimeMillis(), note)

    override suspend fun restore(id: String) = habitDao.restore(id)

    override suspend fun delete(id: String) = habitDao.softDelete(id, System.currentTimeMillis())
    override suspend fun nextSortOrder() = habitDao.nextSortOrder()
    override suspend fun reorder(orderedIds: List<String>) = db.withTransaction {
        orderedIds.forEachIndexed { index, id -> habitDao.setSortOrder(id, index) }
    }

    override fun observeArchivedCompletedDays() = logDao.observeArchivedCompletedDays().map { rows ->
        rows.groupBy({ it.habitId }, { LocalDate.ofEpochDay(it.epochDay) }).mapValues { it.value.toSet() }
    }

    override fun observeLogs(habitId: String) =
        logDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    override suspend fun isCompleted(habitId: String, date: LocalDate) =
        logDao.getLog(habitId, date.toEpochDay())?.completed == true
}
