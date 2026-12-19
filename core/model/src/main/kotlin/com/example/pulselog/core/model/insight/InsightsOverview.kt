package com.example.pulselog.core.model.insight

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Streak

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
