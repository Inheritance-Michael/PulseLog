package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.journal.JournalDaySummary
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalFilter
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface JournalRepository {
    fun observeEntries(tag: String? = null): Flow<List<JournalEntry>>
    fun observeTags(): Flow<List<String>>
    fun observeDaySummaries(from: LocalDate, to: LocalDate): Flow<List<JournalDaySummary>>
    suspend fun save(entry: JournalEntry)
    suspend fun delete(id: String)
    suspend fun getEntries(window: DateWindow): List<JournalEntry>
    fun observeEntries(filter: JournalFilter = JournalFilter()): Flow<List<JournalEntry>>
}