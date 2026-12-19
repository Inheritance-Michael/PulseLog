package com.example.pulselog.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.pulselog.core.database.entity.HabitEntity
import com.example.pulselog.core.database.entity.HabitLogEntity
import com.example.pulselog.core.database.projection.CompletedDay
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitLogDao {

    @Query("""
    SELECT l.* FROM habit_logs l JOIN habits h ON h.id = l.habit_id
    WHERE h.deleted_at IS NULL ORDER BY l.epoch_day
""")
    suspend fun getAllForExport(): List<HabitLogEntity>
    @Query("""
    SELECT l.habit_id AS habit_id, l.epoch_day AS epoch_day
    FROM habit_logs l JOIN habits h ON h.id = l.habit_id
    WHERE l.completed = 1 AND h.archived_at IS NOT NULL AND h.deleted_at IS NULL
""")
    fun observeArchivedCompletedDays(): Flow<List<CompletedDay>>

    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId ORDER BY epoch_day DESC")
    fun observeForHabit(habitId: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habits WHERE id = :id AND deleted_at IS NULL")
    suspend fun getById(id: String): HabitEntity?
    @Query("SELECT * FROM habit_logs WHERE epoch_day = :epochDay")
    fun observeLogsForDay(epochDay: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE epoch_day BETWEEN :from AND :to")
    fun observeLogsBetween(from: Long, to: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT habit_id, epoch_day FROM habit_logs WHERE completed = 1")
    fun observeCompletedDays(): Flow<List<CompletedDay>>

    @Query("SELECT * FROM habit_logs WHERE habit_id = :habitId AND epoch_day = :epochDay")
    suspend fun  getLog(habitId: String, epochDay: Long): HabitLogEntity?

    @Upsert
    suspend fun upsert(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habit_id = :habitId AND epoch_day = :epochDay")
    suspend fun deleteLog(habitId: String, epochDay: Long)
}