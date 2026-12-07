package com.example.pulselog.core.model.journal

import java.time.LocalDate

data class JournalDaySummary(
    val date: LocalDate,
    val entryCount: Int,
    val averageMood: Double,
)
