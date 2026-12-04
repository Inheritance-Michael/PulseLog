package com.example.pulselog.core.database.di

import com.example.pulselog.core.database.repository.HabitRepositoryImpl
import com.example.pulselog.core.database.repository.JournalRepositoryImpl
import com.example.pulselog.core.model.repository.HabitRepository
import com.example.pulselog.core.model.repository.JournalRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindJournalRepository(impl: JournalRepositoryImpl): JournalRepository
}