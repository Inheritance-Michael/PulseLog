package com.example.pulselog.core.database.repository

import com.example.pulselog.core.database.dao.InsightsDao
import com.example.pulselog.core.database.dao.WeeklyInsightDao
import com.example.pulselog.core.database.mapper.toDomain
import com.example.pulselog.core.database.mapper.toEntity
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.insight.HabitMoodStat
import com.example.pulselog.core.model.insight.MoodBaseline
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.MoodScore
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class InsightsRepositoryImpl @Inject constructor(
    private val dao: InsightsDao,
    private val weeklyDao: WeeklyInsightDao,
) : InsightsRepository {

    override fun observeCompletedCounts(window: DateWindow) =
        dao.observeCompletedCounts(window.from.toEpochDay(), window.to.toEpochDay())
            .map { rows -> rows.associate { it.habitId to it.completedDays } }

    override fun observeDayCompletions(window: DateWindow) =
        dao.observeDayCompletions(window.from.toEpochDay(), window.to.toEpochDay())
            .map { rows -> rows.associate { LocalDate.ofEpochDay(it.epochDay) to it.completedCount } }

    override fun observeTotalCompleted() = dao.observeTotalCompleted()

    override fun observeAnyCompletedDays() =
        dao.observeAnyCompletedDays().map { days -> days.map(LocalDate::ofEpochDay).toSet() }

    override fun observeHabitMoodStats(window: DateWindow) =
        dao.observeHabitMoodRows(
            window.from.toEpochDay(), window.to.toEpochDay(), MoodScore.EXCELLENT_DAY_THRESHOLD,
        ).map { rows -> rows.map {
            HabitMoodStat(
                it.habitId,
                it.days,
                it.avgMood,
                it.excellentDays
            )
        } }

    override fun observeMoodBaseline(window: DateWindow) =
        dao.observeMoodBaseline(
            window.from.toEpochDay(), window.to.toEpochDay(), MoodScore.EXCELLENT_DAY_THRESHOLD,
        ).map { MoodBaseline(it.days, it.excellentDays, it.avgMood) }

    override fun observeLatestInsight() = weeklyDao.observeLatest().map { it?.toDomain() }

    override suspend fun saveInsight(insight: WeeklyInsight) {
        weeklyDao.upsert(insight.toEntity())
        weeklyDao.deleteOlderThan(insight.periodEnd.toEpochDay() - 90) // keep ~3 months of history
    }
}