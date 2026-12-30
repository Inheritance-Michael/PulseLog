package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.BackupRepository
import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.domain.repository.ReminderScheduler
import com.example.pulselog.core.domain.repository.SnapshotScheduler
import com.example.pulselog.core.domain.repository.WidgetRefresher
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class WipeAllData @Inject constructor(
    private val habits: HabitRepository,
    private val backup: BackupRepository,
    private val prefs: PreferencesRepository,
    private val reminders: ReminderScheduler,
    private val snapshots: SnapshotScheduler,
    private val widgetRefresher: WidgetRefresher,
) {
    suspend operator fun invoke() {
        // Order matters: collect IDs and stop OS jobs BEFORE the data they point at disappears
        habits.observeActiveHabits().first().forEach { reminders.cancel(it.id) }
        snapshots.apply(enabled = false, minuteOfDay = 0)
        backup.wipeAll()
        prefs.reset()
        widgetRefresher.refresh()
    }
}