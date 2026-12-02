package com.example.pulselog.core.database.entity.relationship

import androidx.room.Embedded
import androidx.room.Relation
import com.example.pulselog.core.database.entity.JournalEntryEntity
import com.example.pulselog.core.database.entity.JournalTagEntity

data class JournalEntryWithTags(
    @Embedded val entry: JournalEntryEntity,
    @Relation(parentColumn = "id", entityColumn = "entry_id")
    val tags: List<JournalTagEntity>,
)