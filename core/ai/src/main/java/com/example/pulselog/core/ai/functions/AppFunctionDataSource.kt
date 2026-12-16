package com.example.pulselog.core.ai.functions

import java.time.LocalDate

/**
 * Data access needed by the assistant actions ([PulseLogActions]).
 *
 * Uses plain values instead of `:core:model` types on purpose: the domain models are being
 * restructured on the database branch, and this keeps that change to a single adapter that
 * implements this interface over the repositories and is bound in Hilt.
 */
interface AppFunctionDataSource {

    /** All active (non-archived) habits with their completion state for [date]. */
    suspend fun getHabits(date: LocalDate): List<HabitSummary>

    /** Marks the habit as completed on [date]. Must be idempotent. */
    suspend fun markHabitCompleted(habitId: String, date: LocalDate)

    /**
     * Saves the mood for [date] as a journal entry. If that day already has an entry, its mood
     * is replaced, and its text is replaced only when [note] is not null.
     *
     * @param moodScore 1 (very low) to 5 (very high), already validated.
     * @param note at most 280 characters, already validated.
     */
    suspend fun recordMood(date: LocalDate, moodScore: Int, note: String?)
}

data class HabitSummary(
    val id: String,
    val title: String,
    val isCompleted: Boolean
)
