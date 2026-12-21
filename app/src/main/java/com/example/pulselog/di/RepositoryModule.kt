package com.example.pulselog.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.pulselog.core.database.PulseLogDatabase
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.dao.InsightsDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.dao.WeeklyInsightDao
import com.example.pulselog.core.database.datastore.repository.PreferencesRepositoryImpl
import com.example.pulselog.core.database.repository.BackupRepositoryImpl
import com.example.pulselog.core.database.repository.ExportRepositoryImpl
import com.example.pulselog.core.database.repository.HabitRepositoryImpl
import com.example.pulselog.core.database.repository.InsightsRepositoryImpl
import com.example.pulselog.core.database.repository.JournalRepositoryImpl
import com.example.pulselog.core.domain.repository.BackupRepository
import com.example.pulselog.core.domain.repository.ExportRepository
import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBackup(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindExport(impl: ExportRepositoryImpl): ExportRepository

    companion object {
        @Provides
        @Singleton
        fun provideHabitRepository(
            db: PulseLogDatabase,
            habitDao: HabitDao,
            logDao: HabitLogDao,
        ): HabitRepository = HabitRepositoryImpl(db, habitDao, logDao)

        @Provides
        @Singleton
        fun provideJournalRepository(
            dao: JournalDao,
        ): JournalRepository = JournalRepositoryImpl(dao)

        @Provides
        @Singleton
        fun provideInsightsRepository(
            dao: InsightsDao,
            weeklyDao: WeeklyInsightDao,
        ): InsightsRepository = InsightsRepositoryImpl(dao, weeklyDao)

        @Provides
        @Singleton
        fun providePreferencesRepository(
            store: DataStore<Preferences>,
        ): PreferencesRepository = PreferencesRepositoryImpl(store)
    }
}
