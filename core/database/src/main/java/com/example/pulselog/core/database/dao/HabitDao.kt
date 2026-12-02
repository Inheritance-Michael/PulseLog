package com.example.pulselog.core.database.dao

import android.service.autofill.Validators.and
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.pulselog.core.database.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived_at is NULL and deleted_at is NULL ORDER BY sort_order,created_at")
    fun observeActive(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE archived_at IS NOT NULL AND deleted_at IS NULL ORDER BY archived_at DESC")
    suspend fun observeArchive(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: String): HabitEntity?

    @Query("UPDATE habits SET archived_at = :at, archived_note = :note WHERE id = :id")
    suspend fun archive(id: String, at: Long, note: String?)

    @Query("UPDATE habits SET archived_at = NULL, archived_note = NULL WHERE id = :id")
    suspend fun restore(id: String)

    @Update
    suspend fun upsertHabit(habit: HabitEntity)

    @Query("UPDATE habits SET deleted_at = :at WHERE id = :id")
    suspend fun softDelete(id: String, at: Long)
}
