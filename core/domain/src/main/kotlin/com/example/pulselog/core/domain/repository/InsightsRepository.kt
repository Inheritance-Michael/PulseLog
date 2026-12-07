package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.insight.HabitMoodStat
import com.example.pulselog.core.model.insight.MoodBaseline
import com.example.pulselog.core.model.insight.WeeklyInsight
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface InsightsRepository {
    fun observeCompletedCounts(window: DateWindow): Flow<Map<String, Int>>
    fun observeDayCompletions(window: DateWindow): Flow<Map<LocalDate, Int>>
    fun observeTotalCompleted(): Flow<Int>
    fun observeAnyCompletedDays(): Flow<Set<LocalDate>>
    fun observeHabitMoodStats(window: DateWindow): Flow<List<HabitMoodStat>>
    fun observeMoodBaseline(window: DateWindow): Flow<MoodBaseline>
    fun observeLatestInsight(): Flow<WeeklyInsight?>
    suspend fun saveInsight(insight: WeeklyInsight)
}