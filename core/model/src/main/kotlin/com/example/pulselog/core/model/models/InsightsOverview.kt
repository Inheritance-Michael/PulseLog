package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.util.DateWindow
import com.example.pulselog.core.model.util.insight.InsightRange


data class InsightsOverview(
    val range: InsightRange,
    val window: DateWindow,
    val overallRate: Float,
    val streak: Streak,
    val totalLogs: Int,
    val adherence: List<HabitAdherence>,
    val consistency: List<ConsistencyCell>,
    val correlations: List<MoodCorrelation>,
)
