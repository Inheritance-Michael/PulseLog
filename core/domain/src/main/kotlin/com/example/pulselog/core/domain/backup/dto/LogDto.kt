package com.example.pulselog.core.domain.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class LogDto(
    val habitId: String,
    val date: String,
    val progress: Int,
    val completed: Boolean
)
