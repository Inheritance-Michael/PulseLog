package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.JournalRepository
import javax.inject.Inject

class DeleteJournalEntry @Inject constructor(
    private val journal: JournalRepository,
) {
    suspend operator fun invoke(id: String) = journal.delete(id)
}
