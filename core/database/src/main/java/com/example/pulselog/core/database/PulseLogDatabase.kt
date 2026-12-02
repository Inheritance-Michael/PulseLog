package com.example.pulselog.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.entity.HabitEntity
import com.example.pulselog.core.database.entity.HabitLogEntity
import com.example.pulselog.core.database.entity.JournalEntryEntity
import com.example.pulselog.core.database.entity.JournalTagEntity

@Database(
    entities = [
        HabitEntity::class,
        JournalEntryEntity::class,
        HabitLogEntity::class,
        JournalTagEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class PulseLogDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun journalEntryDao(): JournalDao
    abstract fun habitLogDao(): HabitLogDao
}
