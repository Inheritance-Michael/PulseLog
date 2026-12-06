package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.util.insight.InsightSource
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
