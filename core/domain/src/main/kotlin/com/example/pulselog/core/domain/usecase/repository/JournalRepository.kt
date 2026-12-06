package com.example.pulselog.core.domain.usecase.repository

import com.example.pulselog.core.model.models.JournalDaySummary
import com.example.pulselog.core.model.models.JournalEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface JournalRepository {
    fun observeEntries(tag: String? = null): Flow<List<JournalEntry>>
    fun observeTags(): Flow<List<String>>
    fun observeDaySummaries(from: LocalDate, to: LocalDate): Flow<List<JournalDaySummary>>
    suspend fun save(entry: JournalEntry)
    suspend fun delete(id: String)
}