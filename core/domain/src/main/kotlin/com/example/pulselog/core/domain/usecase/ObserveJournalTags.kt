package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveJournalTags @Inject constructor(
    private val journal: JournalRepository,
) {
    operator fun invoke(): Flow<List<String>> = journal.observeTags()
}
