package com.example.pulselog.core.domain.backup

import com.example.pulselog.core.model.backup.ExportData
import java.time.ZoneId

object MarkdownExporter {
    fun format(d: ExportData, zone: ZoneId): String = buildString {
        appendLine("# PulseLog journal")
        appendLine()
        d.entries.sortedByDescending { it.createdAt }.groupBy { it.date }.forEach { (date, entries) ->
            appendLine("## $date")
            entries.forEach { e ->
                val time = e.createdAt.atZone(zone).toLocalTime().withSecond(0).withNano(0)
                val tags = e.tags.joinToString(" ") { "#$it" }
                appendLine("- **$time** · ${e.mood.name.lowercase().replace('_', ' ')} $tags".trimEnd())
                appendLine("  " + e.content.replace("\n", "\n  "))
            }
            appendLine()
        }
    }
}