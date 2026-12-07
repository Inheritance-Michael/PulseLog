package com.example.pulselog.di

import com.example.pulselog.core.database.PulseLogDatabase
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.repository.HabitRepositoryImpl
import com.example.pulselog.core.database.repository.InsightsRepositoryImpl
import com.example.pulselog.core.database.repository.JournalRepositoryImpl
import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.domain.repository.JournalRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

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


    @Binds
     fun bindInsightsRepository(impl: InsightsRepositoryImpl): InsightsRepository


}
