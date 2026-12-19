package com.example.pulselog.core.model.insight

import java.time.LocalDate

data class ConsistencyCell(
    val date: LocalDate,
    val completed: Int,
    val scheduled: Int,
    val level: HeatLevel
)
