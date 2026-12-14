package com.example.pulselog.platform

import com.example.pulselog.core.domain.repository.SnapshotScheduler
import javax.inject.Inject

class NoOpSnapshotScheduler @Inject constructor() : SnapshotScheduler {
    override fun apply(enabled: Boolean, minuteOfDay: Int) = Unit
}
