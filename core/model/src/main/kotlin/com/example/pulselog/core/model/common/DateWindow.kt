package com.example.pulselog.core.model.common

import java.time.LocalDate

data class DateWindow(
    val from: LocalDate,
    val to: LocalDate
) {
    val days: Int get() = (to.toEpochDay() - from.toEpochDay()).toInt() + 1
    fun dates(): Sequence<LocalDate> =
        generateSequence(from) { d -> d.plusDays(1).takeIf { !it.isAfter(to) } }
}
