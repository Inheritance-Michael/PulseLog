package com.example.pulselog.platform

import com.example.pulselog.core.domain.repository.WidgetRefresher
import javax.inject.Inject

class NoOpWidgetRefresher @Inject constructor() : WidgetRefresher {
    override suspend fun refresh() = Unit
}
