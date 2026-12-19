package com.example.pulselog.core.domain.usecase.util

import com.example.pulselog.core.model.journal.ContentError

sealed interface SaveJournalResult {
    data class Saved(val id: String) : SaveJournalResult
    data class Invalid(val error: ContentError) : SaveJournalResult
}