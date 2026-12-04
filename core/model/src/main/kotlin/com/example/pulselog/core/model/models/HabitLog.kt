package com.example.pulselog.core.model.models

import java.time.LocalDate

data class HabitLog(
    val habitId: String,
    val date: LocalDate,
    val progress: Int,
    val completed: Boolean
)
