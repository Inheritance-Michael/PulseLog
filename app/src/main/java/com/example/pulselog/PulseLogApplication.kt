package com.example.pulselog

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.example.pulselog.core.domain.usecase.RescheduleReminders
import com.example.pulselog.platform.ReminderReceiver
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PulseLogApplication : Application() {

    @Inject
    lateinit var rescheduleReminders: RescheduleReminders

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createReminderChannel()
        appScope.launch {
            runCatching { rescheduleReminders() }
        }
    }

    private fun createReminderChannel() {
        val channel = NotificationChannel(
            ReminderReceiver.CHANNEL_ID,
            getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = getString(R.string.reminder_channel_description)
        }
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }
}
