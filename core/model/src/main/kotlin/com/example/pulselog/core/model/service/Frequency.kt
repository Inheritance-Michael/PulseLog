package com.example.pulselog.core.model.service

import java.time.DayOfWeek
import java.time.LocalDate

sealed interface Frequency {
    fun isScheduledOn(date: LocalDate): Boolean

    data object Daily : Frequency {
        override fun isScheduledOn(date: LocalDate) = true
    }
    data class TimesPerWeek(val times: Int) : Frequency {
        override fun isScheduledOn(date: LocalDate) = true // any day counts toward the weekly target
    }
    data class SpecificDays(val days: Set<DayOfWeek>) : Frequency {
        override fun isScheduledOn(date: LocalDate) = date.dayOfWeek in days
    }
}
