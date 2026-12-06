package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.util.insight.HeatLevel
import java.time.LocalDate

data class ConsistencyCell(
    val date: LocalDate,
    val completed: Int,
    val scheduled: Int,
    val level: HeatLevel
)
