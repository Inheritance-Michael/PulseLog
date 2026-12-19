package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.domain.repository.SnapshotScheduler
import javax.inject.Inject

class UpdateAutoSnapshot @Inject constructor(
    private val prefs: PreferencesRepository,
    private val scheduler: SnapshotScheduler,
) {
    suspend operator fun invoke(enabled: Boolean, minuteOfDay: Int) {
        prefs.update { it.copy(autoSnapshotEnabled = enabled, autoSnapshotMinuteOfDay = minuteOfDay) }
        scheduler.apply(enabled, minuteOfDay)
    }
}