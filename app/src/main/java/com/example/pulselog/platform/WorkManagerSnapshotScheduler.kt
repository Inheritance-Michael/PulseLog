package com.example.pulselog.platform

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.pulselog.core.domain.repository.SnapshotScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class WorkManagerSnapshotScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: Clock,
) : SnapshotScheduler {

    override fun apply(enabled: Boolean, minuteOfDay: Int) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }

        val now = ZonedDateTime.now(clock)
        var target = now.toLocalDate()
            .atTime(minuteOfDay / 60, minuteOfDay % 60)
            .atZone(now.zone)
        if (!target.isAfter(now)) target = target.plusDays(1)
        val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1)

        val request = PeriodicWorkRequestBuilder<SnapshotWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            request,
        )
    }

    private companion object {
        const val WORK_NAME = "pulselog_daily_snapshot"
    }
}
