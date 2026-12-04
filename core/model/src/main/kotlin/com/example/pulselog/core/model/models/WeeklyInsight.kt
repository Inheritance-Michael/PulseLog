package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.service.InsightSource
import java.time.Instant
import java.time.LocalDate
import java.time.Period

data class WeeklyInsight(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val summaryText: String,
    val keyTrends: List<String>,
    val actionItems: List<String>,
    val source: InsightSource,
    val generatedAt: Instant
)
