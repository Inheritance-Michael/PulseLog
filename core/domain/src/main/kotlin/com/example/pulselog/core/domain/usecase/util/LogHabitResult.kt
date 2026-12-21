package com.example.pulselog.core.domain.usecase.util

sealed interface LogHabitResult {
    data object Logged : LogHabitResult
    data object AlreadyDone : LogHabitResult
    data object NotFound : LogHabitResult
}