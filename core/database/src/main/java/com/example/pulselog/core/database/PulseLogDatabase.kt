package com.example.pulselog.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.dao.InsightsDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.dao.WeeklyInsightDao
import com.example.pulselog.core.database.entity.HabitEntity
import com.example.pulselog.core.database.entity.HabitLogEntity
import com.example.pulselog.core.database.entity.JournalEntryEntity
import com.example.pulselog.core.database.entity.JournalTagEntity
import com.example.pulselog.core.database.entity.WeeklyInsightEntity

@Database(
    entities = [
        HabitEntity::class, HabitLogEntity::class,
        JournalEntryEntity::class, JournalTagEntity::class,
        WeeklyInsightEntity::class,
    ],
    version = 1,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class PulseLogDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun journalDao(): JournalDao
    abstract fun insightsDao(): InsightsDao
    abstract fun weeklyInsightDao(): WeeklyInsightDao

    companion object{
        const val DB_VERSION = 2   // @Database(version = DB_VERSION, ...) and the restore check both use it
        const val DB_NAME = "pulselog.db"
    }
}
