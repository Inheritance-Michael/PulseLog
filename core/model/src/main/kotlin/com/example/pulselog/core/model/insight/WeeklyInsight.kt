package com.example.pulselog.core.model.insight

import java.time.Instant
import java.time.LocalDate

data class WeeklyInsight(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val summaryText: String,
    val keyTrends: List<String>,
    val actionItems: List<String>,
    val source: InsightSource,
    val generatedAt: Instant
)
