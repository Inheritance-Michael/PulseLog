package com.example.pulselog.core.domain.usecase


import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.model.common.CalibrationStatus
import com.example.pulselog.core.model.common.DashboardHeader
import com.example.pulselog.core.model.habit.StreakCalculator
import com.example.pulselog.core.model.insight.InsightRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class ObserveDashboardHeader @Inject constructor(
    private val insights: InsightsRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<DashboardHeader> = insights.observeAnyCompletedDays().map { days ->
        val today = LocalDate.now(clock)
        val required = InsightRules.MIN_DAYS_FOR_INSIGHT
        DashboardHeader(
            streak = StreakCalculator.compute(days, today),
            completedToday = today in days, // the "+1 today" chip
            calibration = CalibrationStatus(minOf(days.size, required), required),
        )
    }
}