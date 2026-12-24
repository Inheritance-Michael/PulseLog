package com.example.pulselog.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> {
                val pending = goAsync()
                val entry = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    PlatformEntryPoint::class.java,
                )
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        entry.rescheduleReminders()()
                        entry.widgetRefresher().refresh()
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}
