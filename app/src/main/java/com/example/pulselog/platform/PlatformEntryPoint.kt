package com.example.pulselog.platform

import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.domain.repository.ReminderScheduler
import com.example.pulselog.core.domain.repository.WidgetRefresher
import com.example.pulselog.core.domain.usecase.CreateSnapshot
import com.example.pulselog.core.domain.usecase.GetHabit
import com.example.pulselog.core.domain.usecase.LogHabit
import com.example.pulselog.core.domain.usecase.RescheduleReminders
import com.example.pulselog.core.domain.usecase.ShouldRemind
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PlatformEntryPoint {
    fun shouldRemind(): ShouldRemind
    fun getHabit(): GetHabit
    fun logHabit(): LogHabit
    fun rescheduleReminders(): RescheduleReminders
    fun reminderScheduler(): ReminderScheduler
    fun widgetRefresher(): WidgetRefresher
    fun preferencesRepository(): PreferencesRepository
    fun createSnapshot(): CreateSnapshot
}
