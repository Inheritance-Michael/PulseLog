package com.example.pulselog.core.database.service

import com.example.pulselog.core.model.models.Streak
import java.time.LocalDate

object StreakCalculator {
    fun compute(
        completed: Set<LocalDate>,
        today: LocalDate,
        isScheduled: (LocalDate) -> Boolean = { true },
    ): Streak {
        if (completed.isEmpty()) return Streak(0, 0)
        val first = completed.min()

        // Current: today not done yet? Don't break the streak, start from yesterday.
        var cursor = today
        if (cursor !in completed && isScheduled(cursor)) cursor = cursor.minusDays(1)
        var current = 0
        while (!cursor.isBefore(first)) {
            if (cursor in completed) current++
            else if (isScheduled(cursor)) break // missed a scheduled day
            cursor = cursor.minusDays(1)
        }

        // Longest: walk forward through history once.
        var run = 0
        var longest = 0
        var day = first
        while (!day.isAfter(today)) {
            if (day in completed) { run++; longest = maxOf(longest, run) }
            else if (isScheduled(day)) run = 0
            day = day.plusDays(1)
        }
        return Streak(current, longest)
    }
}