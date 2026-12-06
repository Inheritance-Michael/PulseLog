package com.example.pulselog.core.model.service.insight_util

import com.example.pulselog.core.model.service.DateWindow
import java.time.LocalDate

enum class InsightRange(val days: Int?) {
    LAST_7_DAYS(7),
    LAST_30_DAYS(30),
    LAST_90_DAYS(90), ALL_TIME(null);

    fun window(today: LocalDate, earliest: LocalDate) =
        DateWindow(from = days?.let { today.minusDays(it - 1L) } ?: earliest, to = today)
}