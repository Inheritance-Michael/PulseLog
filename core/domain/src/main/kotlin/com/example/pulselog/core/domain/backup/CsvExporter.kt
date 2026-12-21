package com.example.pulselog.core.domain.backup

import com.example.pulselog.core.model.backup.ExportData

object CsvExporter {
    fun format(d: ExportData): String {
        val habits = d.habits.associateBy { it.id }
        return buildString {
            appendLine("habit_id,habit,category,date,progress,goal,unit,completed")
            for (log in d.logs) {
                val h = habits[log.habitId] ?: continue
                appendLine(
                    listOf(h.id, h.title, h.category.name, log.date.toString(), log.progress.toString(),
                        h.goal.target.toString(), h.goal.unit, log.completed.toString())
                        .joinToString(",") { cell(it) }
                )
            }
        }
    }

    private fun cell(raw: String): String {
        val safe = if (raw.firstOrNull() in setOf('=', '+', '-', '@')) "'$raw" else raw
        return if (safe.any { it == ',' || it == '"' || it == '\n' }) "\"${safe.replace("\"", "\"\"")}\"" else safe
    }
}