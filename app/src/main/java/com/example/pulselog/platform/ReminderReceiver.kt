package com.example.pulselog.platform

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.pulselog.MainActivity
import com.example.pulselog.R
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val pending = goAsync()
        val appContext = context.applicationContext
        val entry = EntryPointAccessors.fromApplication(appContext, PlatformEntryPoint::class.java)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_MARK_DONE -> {
                        entry.logHabit()(habitId)
                        appContext.getSystemService(NotificationManager::class.java)
                            ?.cancel(habitId.hashCode())
                    }
                    ACTION_REMIND -> {
                        if (entry.shouldRemind()(habitId)) {
                            val title = intent.getStringExtra(EXTRA_HABIT_TITLE)
                                ?: entry.getHabit()(habitId)?.title
                                ?: appContext.getString(R.string.app_name)
                            showNotification(appContext, habitId, title)
                        }
                        entry.getHabit()(habitId)?.let { entry.reminderScheduler().schedule(it) }
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun showNotification(context: Context, habitId: String, title: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context,
            habitId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(EXTRA_HABIT_ID, habitId)
        }
        val donePi = PendingIntent.getBroadcast(
            context,
            habitId.hashCode() + 1,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(context.getString(R.string.reminder_notification_body))
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .addAction(0, context.getString(R.string.reminder_mark_done), donePi)
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(habitId.hashCode(), notification)
    }

    companion object {
        const val CHANNEL_ID = "habit_reminders"
        const val ACTION_REMIND = "com.example.pulselog.action.REMIND"
        const val ACTION_MARK_DONE = "com.example.pulselog.action.MARK_DONE"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_HABIT_TITLE = "extra_habit_title"
    }
}
