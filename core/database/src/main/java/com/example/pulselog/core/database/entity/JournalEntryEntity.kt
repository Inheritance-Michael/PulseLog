package com.example.pulselog.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries", indices = [Index("created_at"), Index("epoch_day")])
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val content: String,
    val mood: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "epoch_day") val epochDay: Long, // local day at write time
)