package com.example.pulselog.core.model.service.insight_util

import com.example.pulselog.core.model.service.HeatLevel
import java.time.LocalDate

data class ConsistencyCell(
    val date: LocalDate,
    val completed: Int,
    val scheduled: Int,
    val level: HeatLevel
)
