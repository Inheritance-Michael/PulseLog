package com.example.pulselog.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.pulselog.core.model.JournalEntry
import com.example.pulselog.core.model.MoodScore
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "journal_entries", indices = [Index("created_at"), Index("epoch_day")])
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val content: String,
    val mood: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "epoch_day") val epochDay: Long, // local day at write time
)