package com.example.pulselog.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.pulselog.core.database.entity.HabitLogEntity
import com.example.pulselog.core.database.projection.CompletedDay
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitLogDao {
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