package com.example.pulselog.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index


@Entity(
    tableName = "journal_tags",
    primaryKeys = ["entry_id", "tag"],
    foreignKeys = [ForeignKey(
        entity = JournalEntryEntity::class,
        parentColumns = ["id"],
        childColumns = ["entry_id"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("tag")],
)
data class JournalTagEntity(
    @ColumnInfo(name = "entry_id") val entryId: String,
    val tag: String,
)

