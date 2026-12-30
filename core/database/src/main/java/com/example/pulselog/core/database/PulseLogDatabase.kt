package com.example.pulselog.core.database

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
    version = PulseLogDatabase.DB_VERSION,
    exportSchema = true,
)
abstract class PulseLogDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun journalDao(): JournalDao
    abstract fun insightsDao(): InsightsDao
    abstract fun weeklyInsightDao(): WeeklyInsightDao

    companion object{
        // @Database(version = DB_VERSION, ...) and the restore check both use it.
        // Version 1 is the baseline schema (schemas/.../1.json); bump it and add an AutoMigration for changes.
        const val DB_VERSION = 1
        const val DB_NAME = "pulselog.db"
    }
}
