package com.example.pulselog.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.pulselog.core.domain.repository.WidgetRefresher
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class GlanceWidgetRefresher @Inject constructor(
    @ApplicationContext private val context: Context,
) : WidgetRefresher {
    override suspend fun refresh() {
        runCatching { PulseLogWidget().updateAll(context) }
    }
}
