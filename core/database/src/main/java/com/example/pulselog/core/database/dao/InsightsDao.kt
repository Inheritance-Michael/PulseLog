package com.example.pulselog.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.pulselog.core.database.projection.DayCountRow
import com.example.pulselog.core.database.projection.HabitCountRow
import com.example.pulselog.core.database.projection.HabitMoodRow
import com.example.pulselog.core.database.projection.MoodBaselineRow
import com.example.pulselog.core.database.service.Sql
import kotlinx.coroutines.flow.Flow

@Dao
interface InsightsDao {
    @Query("""
        SELECT l.habit_id AS habit_id, COUNT(*) AS completed_days
        FROM habit_logs l JOIN habits h ON h.id = l.habit_id
        WHERE l.completed = 1 AND ${Sql.ACTIVE_HABIT} AND l.epoch_day BETWEEN :from AND :to
        GROUP BY l.habit_id
    """)
    fun observeCompletedCounts(from: Long, to: Long): Flow<List<HabitCountRow>>

    @Query("""
        SELECT l.epoch_day AS epoch_day, COUNT(*) AS completed_count
        FROM habit_logs l JOIN habits h ON h.id = l.habit_id
        WHERE l.completed = 1 AND ${Sql.ACTIVE_HABIT} AND l.epoch_day BETWEEN :from AND :to
        GROUP BY l.epoch_day
    """)
    fun observeDayCompletions(from: Long, to: Long): Flow<List<DayCountRow>>

    // Lifetime count; archived history counts, soft-deleted habits don't
    @Query("""
        SELECT COUNT(*) FROM habit_logs l JOIN habits h ON h.id = l.habit_id
        WHERE l.completed = 1 AND h.deleted_at IS NULL
    """)
    fun observeTotalCompleted(): Flow<Int>

    @Query("""
        SELECT DISTINCT l.epoch_day FROM habit_logs l JOIN habits h ON h.id = l.habit_id
        WHERE l.completed = 1 AND ${Sql.ACTIVE_HABIT} ORDER BY l.epoch_day
    """)
    fun observeAnyCompletedDays(): Flow<List<Long>>

    // The correlation join. It only works because both tables share the same "day" key (epoch_day).
    @Query("""
        SELECT l.habit_id AS habit_id, COUNT(*) AS days, AVG(d.mood) AS avg_mood,
               SUM(CASE WHEN d.mood >= :threshold THEN 1 ELSE 0 END) AS excellent_days
        FROM habit_logs l
        JOIN habits h ON h.id = l.habit_id
        JOIN (SELECT epoch_day, AVG(mood) AS mood FROM journal_entries GROUP BY epoch_day) d
          ON d.epoch_day = l.epoch_day
        WHERE l.completed = 1 AND ${Sql.ACTIVE_HABIT} AND l.epoch_day BETWEEN :from AND :to
        GROUP BY l.habit_id
    """)
    fun observeHabitMoodRows(from: Long, to: Long, threshold: Double): Flow<List<HabitMoodRow>>

    @Query("""
        SELECT COUNT(*) AS days,
               COALESCE(SUM(CASE WHEN mood >= :threshold THEN 1 ELSE 0 END), 0) AS excellent_days,
               AVG(mood) AS avg_mood
        FROM (SELECT epoch_day, AVG(mood) AS mood FROM journal_entries
              WHERE epoch_day BETWEEN :from AND :to GROUP BY epoch_day)
    """)
    fun observeMoodBaseline(from: Long, to: Long, threshold: Double): Flow<MoodBaselineRow>
}