package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.backup.CsvExporter
import com.example.pulselog.core.domain.backup.JsonExporter
import com.example.pulselog.core.domain.backup.MarkdownExporter
import com.example.pulselog.core.domain.repository.ExportRepository
import com.example.pulselog.core.model.backup.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.time.Clock
import javax.inject.Inject

class Export @Inject constructor(
    private val source: ExportRepository,
    private val clock: Clock,
) {
    /** habitIds != null = single-habit export (the Archive screen's "Export .csv") */
    suspend operator fun invoke(format: ExportFormat, out: OutputStream, habitIds: Set<String>? = null) {
        val all = source.loadAll()
        val data = if (habitIds == null) all else all.copy(
            habits = all.habits.filter { it.id in habitIds },
            logs = all.logs.filter { it.habitId in habitIds },
            entries = emptyList(),
        )
        val text = when (format) {
            ExportFormat.JSON -> JsonExporter.format(data)
            ExportFormat.CSV -> CsvExporter.format(data)
            ExportFormat.MARKDOWN -> MarkdownExporter.format(data, clock.zone)
        }
        withContext(Dispatchers.IO) { out.write(text.toByteArray(Charsets.UTF_8)); out.flush() }
    }
}
