package com.example.pulselog.core.domain.usecase.util

import com.example.pulselog.core.model.habit.HabitError

sealed interface SaveHabitResult {
    data class Saved(val id: String): SaveHabitResult
    data class Invalid(val error: Set<HabitError>): SaveHabitResult
}