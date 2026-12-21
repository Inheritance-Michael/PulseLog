package com.example.pulselog.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.pulselog.core.database.entity.JournalEntryEntity
import com.example.pulselog.core.database.entity.JournalTagEntity
import com.example.pulselog.core.database.entity.relationship.JournalEntryWithTags
import com.example.pulselog.core.database.projection.DayMood
import kotlinx.coroutines.flow.Flow

@Dao
abstract class JournalDao {
   @Transaction
   @Query("SELECT * FROM journal_entries ORDER BY created_at DESC")
   abstract fun observeAll(): Flow<List<JournalEntryWithTags>>

   @Transaction
   @Query("""
       SELECT * FROM journal_entries
       WHERE id IN (SELECT entry_id FROM journal_tags WHERE tag = :tag)
       ORDER BY created_at DESC
   """)
   abstract fun observeByTag(tag: String): Flow<List<JournalEntryWithTags>>

   @Query("SELECT DISTINCT tag FROM journal_tags ORDER BY tag")
   abstract fun observeAllTags(): Flow<List<String>>

    @Query("""
        SELECT epoch_day, COUNT(*) AS entryCount, AVG(mood) AS avgMood
        FROM journal_entries WHERE epoch_day BETWEEN :from AND :to
        GROUP BY epoch_day
    """)
    abstract fun observeDayMoods(from: Long, to: Long): Flow<List<DayMood>>

    @Query("DELETE FROM journal_entries WHERE id = :id")
    abstract suspend fun deleteById(id: String)

    @Upsert
    protected abstract suspend fun upsertEntry(entry: JournalEntryEntity)
    @Insert protected abstract suspend fun insertTags(tags: List<JournalTagEntity>)
    @Query("DELETE FROM journal_tags WHERE entry_id = :entryId")
    protected abstract suspend fun deleteTags(entryId: String)

    @Transaction
    open suspend fun save(entry: JournalEntryEntity, tags: List<JournalTagEntity>) {
        upsertEntry(entry)
        deleteTags(entry.id)
        insertTags(tags)
    }

    @Transaction
    @Query("SELECT * FROM journal_entries WHERE epoch_day BETWEEN :from AND :to ORDER BY created_at")
    abstract suspend fun getBetween(from: Long, to: Long): List<JournalEntryWithTags>

    @Transaction @Query("SELECT * FROM journal_entries ORDER BY created_at")
    abstract suspend fun getAll(): List<JournalEntryWithTags>

    @Query("SELECT COUNT(*) FROM journal_entries")
    abstract fun observeCount(): Flow<Int>

    @Transaction
    @Query("""
    SELECT * FROM journal_entries
    WHERE (:mood IS NULL OR mood = :mood)
      AND (:text IS NULL OR content LIKE '%' || :text || '%' ESCAPE '\')
      AND (:tag IS NULL OR id IN (SELECT entry_id FROM journal_tags WHERE tag = :tag))
    ORDER BY created_at DESC
    """)
    abstract fun observeFiltered(mood: Int?, text: String?, tag: String?): Flow<List<JournalEntryWithTags>>
}
