package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.journal.JournalDaySummary
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveJournalDays @Inject constructor(
    private val journal: JournalRepository,
) {
    operator fun invoke(window: DateWindow): Flow<List<JournalDaySummary>> =
        journal.observeDaySummaries(window.from, window.to)
}
