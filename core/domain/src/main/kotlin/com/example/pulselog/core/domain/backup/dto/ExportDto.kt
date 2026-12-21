package com.example.pulselog.core.domain.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ExportDto(
    val schema: Int, val exportedAt: String,
    val habits: List<HabitDto>, val logs: List<LogDto>, val journal: List<EntryDto>,
)
