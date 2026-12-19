package com.example.pulselog.di

import android.content.Context
import androidx.room.Room
import com.example.pulselog.core.database.PulseLogDatabase
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.dao.InsightsDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.dao.WeeklyInsightDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePulseLogDatabase(
        @ApplicationContext context: Context,
    ): PulseLogDatabase = Room.databaseBuilder(
        context,
        PulseLogDatabase::class.java,
        "pulselog.db",
    ).build()

    @Provides
    fun provideHabitDao(database: PulseLogDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideHabitLogDao(database: PulseLogDatabase): HabitLogDao = database.habitLogDao()

    @Provides
    fun provideJournalDao(database: PulseLogDatabase): JournalDao = database.journalDao()

    @Provides
    fun provideInsightsDao(database: PulseLogDatabase): InsightsDao = database.insightsDao()

    @Provides
    fun provideWeeklyInsightDao(database: PulseLogDatabase): WeeklyInsightDao = database.weeklyInsightDao()
}
