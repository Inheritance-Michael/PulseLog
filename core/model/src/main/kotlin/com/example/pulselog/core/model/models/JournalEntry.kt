package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.service.MoodScore
import java.time.Instant
import java.time.LocalDate


data class JournalEntry(
    val id: String,
    val content: String,
    val mood: MoodScore,
    val tags: List<String>,
    val createdAt: Instant,
    val date: LocalDate
)
