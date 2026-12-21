package com.example.pulselog.core.model.backup

import com.example.pulselog.core.model.journal.JournalEntry

data class StorageStats(
    val sizeByte: Long,
    val checkIns: Int,
    val journalEntries: Int
)
