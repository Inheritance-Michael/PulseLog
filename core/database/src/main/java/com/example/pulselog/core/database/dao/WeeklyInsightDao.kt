package com.example.pulselog.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.pulselog.core.database.entity.WeeklyInsightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeeklyInsightDao {
    @Query("SELECT * FROM weekly_insights ORDER BY period_end DESC LIMIT 1")
    fun observeLatest(): Flow<WeeklyInsightEntity?>

    @Upsert
    suspend fun upsert(entity: WeeklyInsightEntity)

    @Query("DELETE FROM weekly_insights WHERE period_end < :beforeEpochDay")
    suspend fun deleteOlderThan(beforeEpochDay: Long)
}