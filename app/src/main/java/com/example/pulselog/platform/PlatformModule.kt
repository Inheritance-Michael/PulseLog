package com.example.pulselog.platform

import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.domain.repository.ReminderScheduler
import com.example.pulselog.core.domain.repository.SnapshotScheduler
import com.example.pulselog.core.domain.repository.WidgetRefresher
import com.example.pulselog.widget.GlanceWidgetRefresher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformModule {

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler

    @Binds
    @Singleton
    abstract fun bindSnapshotScheduler(impl: WorkManagerSnapshotScheduler): SnapshotScheduler

    @Binds
    @Singleton
    abstract fun bindWidgetRefresher(impl: GlanceWidgetRefresher): WidgetRefresher

    @Binds
    @Singleton
    abstract fun bindInsightGenerator(impl: RuleBasedInsightGenerator): InsightGenerator
}
