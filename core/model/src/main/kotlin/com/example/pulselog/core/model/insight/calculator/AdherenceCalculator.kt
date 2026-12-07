package com.example.pulselog.core.model.insight.calculator

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.insight.HabitAdherence
import java.time.ZoneId

object AdherenceCalculator {
    fun compute(
        habits: List<Habit>,
        completedByHabit: Map<String, Int>,
        window: DateWindow,
        zone: ZoneId,
    ): List<HabitAdherence> = habits.mapNotNull { habit ->
        // A habit created 3 days ago can't be "missing" the 27 days before it existed
        val start = maxOf(window.from, habit.createdAt.atZone(zone).toLocalDate())
        if (start.isAfter(window.to)) return@mapNotNull null
        HabitAdherence(
            habit,
            completedByHabit[habit.id] ?: 0,
            habit.frequency.expectedCompletions(DateWindow(start, window.to)),
        )
    }

    fun overallRate(list: List<HabitAdherence>): Float {
        val expected = list.sumOf { it.expectedDays }
        if (expected == 0) return 0f
        return list.sumOf { minOf(it.completedDays, it.expectedDays) }.toFloat() / expected
    }
}
