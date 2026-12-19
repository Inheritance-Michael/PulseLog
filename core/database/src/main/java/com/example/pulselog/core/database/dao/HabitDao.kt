package com.example.pulselog.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.pulselog.core.database.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived_at IS NULL AND deleted_at IS NULL ORDER BY sort_order, created_at")
    fun observeActive(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE archived_at IS NOT NULL AND deleted_at IS NULL ORDER BY archived_at DESC")
    fun observeArchived(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: String): HabitEntity?

    @Query("UPDATE habits SET archived_at = :at, archived_note = :note WHERE id = :id")
    suspend fun archive(id: String, at: Long, note: String?)

    @Query("UPDATE habits SET archived_at = NULL, archived_note = NULL WHERE id = :id")
    suspend fun restore(id: String)

    @Query("SELECT COALESCE(MAX(sort_order), -1) + 1 FROM habits")
    suspend fun nextSortOrder(): Int

    @Query("UPDATE habits SET sort_order = :order WHERE id = :id")
    suspend fun setSortOrder(id: String, order: Int)

    @Upsert
    suspend fun upsert(habit: HabitEntity)

    @Query("UPDATE habits SET deleted_at = :at WHERE id = :id")
    suspend fun softDelete(id: String, at: Long)

    @Query("SELECT * FROM habits WHERE deleted_at IS NULL ORDER BY sort_order, created_at")
    suspend fun getAllNotDeleted(): List<HabitEntity>

    @Query("DELETE FROM habits WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun purgeDeleted(before: Long)
}
