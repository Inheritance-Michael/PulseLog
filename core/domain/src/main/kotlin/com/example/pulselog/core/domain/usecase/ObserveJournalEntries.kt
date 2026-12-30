package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalFilter
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveJournalEntries @Inject constructor(
    private val journal: JournalRepository,
) {
    operator fun invoke(filter: JournalFilter = JournalFilter()): Flow<List<JournalEntry>> =
        journal.observeEntries(filter)
}
