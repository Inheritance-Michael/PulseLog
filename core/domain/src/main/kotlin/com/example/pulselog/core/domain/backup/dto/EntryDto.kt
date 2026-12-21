package com.example.pulselog.core.domain.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class EntryDto(
    val id: String,
    val content: String,
    val mood: Int,
    val tags: List<String>,
    val createdAt: String,
    val date: String,
)
