package com.example.pulselog.core.model.habit

import com.example.pulselog.core.model.common.DateWindow
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

sealed interface Frequency {
    fun isScheduledOn(date: LocalDate): Boolean
    fun expectedCompletions(window: DateWindow): Int

    data object Daily : Frequency {
        override fun isScheduledOn(date: LocalDate) = true
        override fun expectedCompletions(window: DateWindow) = window.days
    }

    data class TimesPerWeek(val times: Int) : Frequency {
        override fun isScheduledOn(date: LocalDate) = true
        override fun expectedCompletions(window: DateWindow) =
            maxOf(1, (times * window.days / 7.0).roundToInt())
    }

    data class SpecificDays(val days: Set<DayOfWeek>) : Frequency {
        override fun isScheduledOn(date: LocalDate) = date.dayOfWeek in days
        override fun expectedCompletions(window: DateWindow) =
            window.dates().count { it.dayOfWeek in days }
    }
}
