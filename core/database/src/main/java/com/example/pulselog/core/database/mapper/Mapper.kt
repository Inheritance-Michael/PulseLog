package com.example.pulselog.core.database.mapper

import com.example.pulselog.core.database.entity.HabitEntity
import com.example.pulselog.core.database.entity.HabitLogEntity
import com.example.pulselog.core.database.entity.JournalEntryEntity
import com.example.pulselog.core.database.entity.JournalTagEntity
import com.example.pulselog.core.database.entity.WeeklyInsightEntity
import com.example.pulselog.core.database.entity.relationship.JournalEntryWithTags
import com.example.pulselog.core.database.projection.DayMood
import com.example.pulselog.core.database.service.FrequencyType
import com.example.pulselog.core.model.habit.Frequency
import com.example.pulselog.core.model.habit.Goal
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitLog
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.JournalDaySummary
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.MoodScore
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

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

internal fun JournalEntryWithTags.toDomain() = JournalEntry(
    id = entry.id,
    content = entry.content,
    mood = MoodScore.fromValue(entry.mood),
    tags = tags.map { it.tag }.sorted(),
    createdAt = Instant.ofEpochMilli(entry.createdAt),
    date = LocalDate.ofEpochDay(entry.epochDay),
)

internal fun JournalEntry.toEntity() = JournalEntryEntity(
    id = id,
    content = content,
    mood = mood.value,
    createdAt = createdAt.toEpochMilli(),
    epochDay = date.toEpochDay(),
)

internal fun WeeklyInsightEntity.toDomain() = WeeklyInsight(
    periodStart = LocalDate.ofEpochDay(periodStart),
    periodEnd = LocalDate.ofEpochDay(periodEnd),
    summaryText = summary,
    keyTrends = decodeList(trendsJson),
    actionItems = decodeList(actionsJson),
    source = source,
    generatedAt = Instant.ofEpochMilli(generatedAt),
)

internal fun WeeklyInsight.toEntity() = WeeklyInsightEntity(
    periodEnd = periodEnd.toEpochDay(),
    periodStart = periodStart.toEpochDay(),
    summary = summaryText,
    trendsJson = json.encodeToString(keyTrends),
    actionsJson = json.encodeToString(actionItems),
    source = source,
    generatedAt = generatedAt.toEpochMilli(),
)

private val json = Json
private fun decodeList(raw: String) =
    runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())

internal fun JournalEntry.toTagEntities() = tags.map { JournalTagEntity(entryId = id, tag = it) }

internal fun DayMood.toDomain() =
    JournalDaySummary(LocalDate.ofEpochDay(epochDay), entryCount, avgMood)

internal fun HabitLogEntity.toDomain() =
    HabitLog(habitId, LocalDate.ofEpochDay(epochDay), progress, completed)

private fun Set<DayOfWeek>.toMask() = fold(0) { acc, d -> acc or (1 shl (d.value - 1)) }
private fun Int.toDays() = DayOfWeek.entries.filter { this and (1 shl (it.value - 1)) != 0 }.toSet()