package com.example.pulselog.core.database.mapper

import com.example.pulselog.core.database.entity.HabitEntity
import com.example.pulselog.core.database.service.FrequencyType
import com.example.pulselog.core.model.models.Goal
import com.example.pulselog.core.model.models.Habit
import com.example.pulselog.core.model.service.Frequency
import java.time.DayOfWeek
import java.time.Instant

internal fun HabitEntity.toDomain() = Habit(
    id = id,
    title = title,
    description = description,
    category = category,
    iconKey = iconKey,
    accentColor = accentColor,
    frequency = when (frequencyType) {
        FrequencyType.DAILY -> Frequency.Daily
        FrequencyType.TIMES_PER_WEEK -> Frequency.TimesPerWeek(frequencyTimes)
        FrequencyType.SPECIFIC_DAYS -> Frequency.SpecificDays(
            frequencyDaysMask.toDays()
        )
    },
    goal = Goal(goalTarget, goalUnit),
    reminderMinuteOfDay = reminderMinute,
    showOnWidget = showOnWidget, sortOrder = sortOrder,
    createdAt = Instant.ofEpochMilli(createdAt),
    archivedAt = archivedAt?.let(Instant::ofEpochMilli),
    archiveNote = archivedNote,
)

internal fun Habit.toEntity() = HabitEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    iconKey = iconKey,
    accentColor = accentColor,
    frequencyType = when (frequency) {
        Frequency.Daily -> FrequencyType.DAILY
        is Frequency.TimesPerWeek -> FrequencyType.TIMES_PER_WEEK
        is Frequency.SpecificDays -> FrequencyType.SPECIFIC_DAYS
    },
    frequencyTimes = (frequency as? Frequency.TimesPerWeek)?.times ?: 0,
    frequencyDaysMask = (frequency as? Frequency.SpecificDays)?.days?.toMask() ?: 0,
    goalTarget = goal.target,
    goalUnit = goal.unit,
    reminderMinute = reminderMinuteOfDay,
    showOnWidget = showOnWidget,
    sortOrder = sortOrder,
    createdAt = createdAt.toEpochMilli(),
    archivedAt = archivedAt?.toEpochMilli(),
    archivedNote = archiveNote,
    deleteAt = null,
)

private fun Set<DayOfWeek>.toMask() = fold(0) { acc, d -> acc or (1 shl (d.value - 1)) }
private fun Int.toDays() = DayOfWeek.entries.filter { this and (1 shl (it.value - 1)) != 0 }.toSet()