package com.example.pulselog.core.model.insight.calculator

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.insight.ConsistencyCell
import com.example.pulselog.core.model.insight.HeatLevel
import java.time.LocalDate
import java.time.ZoneId

object ConsistencyCalculator {
    fun build(
        window: DateWindow,
        habits: List<Habit>,
        completedByDay: Map<LocalDate, Int>,
        zone: ZoneId,
    ): List<ConsistencyCell> {
        val created = habits.associate { it.id to it.createdAt.atZone(zone).toLocalDate() }
        return window.dates().map { date ->
            val scheduled = habits.count { created.getValue(it.id) <= date && it.frequency.isScheduledOn(date) }
            val done = completedByDay[date] ?: 0
            ConsistencyCell(date, done, scheduled, HeatLevel.of(done, scheduled))
        }.toList()
    }
}
