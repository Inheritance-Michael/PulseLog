package com.example.pulselog.core.model.habit

import java.time.LocalTime
import java.time.ZonedDateTime

object ReminderCalculator {
    fun nextTrigger(habit: Habit, now: ZonedDateTime): ZonedDateTime? {
        val minute = habit.reminderMinuteOfDay ?: return null
        if (habit.archivedAt != null) return null
        val time = LocalTime.of(minute / 60, minute % 60)
        return generateSequence(now.toLocalDate()) { it.plusDays(1) }
            .take(8) // a week always contains a scheduled day
            .map { it.atTime(time).atZone(now.zone) }
            .firstOrNull { it.isAfter(now) && habit.frequency.isScheduledOn(it.toLocalDate()) }
    }
}