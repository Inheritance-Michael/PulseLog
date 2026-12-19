package com.example.pulselog.core.domain.backup

import com.example.pulselog.core.domain.backup.dto.EntryDto
import com.example.pulselog.core.domain.backup.dto.ExportDto
import com.example.pulselog.core.domain.backup.dto.HabitDto
import com.example.pulselog.core.domain.backup.dto.LogDto
import com.example.pulselog.core.model.backup.ExportData
import com.example.pulselog.core.model.habit.Frequency
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object JsonExporter {
    const val SCHEMA_VERSION = 1 // bump whenever the exported shape changes
    private val json = Json { prettyPrint = true }

    fun format(d: ExportData): String = json.encodeToString(
        ExportDto(
            schema = SCHEMA_VERSION,
            exportedAt = d.exportedAt.toString(),
            habits = d.habits.map { h ->
                val f = h.frequency
                HabitDto(
                    h.id, h.title, h.description, h.category.name, h.iconKey, h.accentColor,
                    frequency = when (f) {
                        Frequency.Daily -> "DAILY"
                        is Frequency.TimesPerWeek -> "TIMES_PER_WEEK"
                        is Frequency.SpecificDays -> "SPECIFIC_DAYS"
                    },
                    timesPerWeek = (f as? Frequency.TimesPerWeek)?.times,
                    days = (f as? Frequency.SpecificDays)?.days?.map { it.name },
                    goalTarget = h.goal.target, goalUnit = h.goal.unit,
                    reminderMinute = h.reminderMinuteOfDay, showOnWidget = h.showOnWidget,
                    sortOrder = h.sortOrder, createdAt = h.createdAt.toString(),
                    archivedAt = h.archivedAt?.toString(), archiveNote = h.archiveNote,
                )
            },
            logs = d.logs.map { LogDto(it.habitId, it.date.toString(), it.progress, it.completed) },
            journal = d.entries.map {
                EntryDto(it.id, it.content, it.mood.value, it.tags, it.createdAt.toString(), it.date.toString())
            },
        )
    )
}