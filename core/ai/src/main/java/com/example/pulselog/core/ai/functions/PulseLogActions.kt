package com.example.pulselog.core.ai.functions

import java.time.Clock
import java.time.LocalDate

/**
 * Behaviour behind the assistant actions. Kept free of Android and AppFunctions types so every
 * rule here is unit-testable; [BasePulseLogAppFunctionService] only maps results to the platform.
 */
class PulseLogActions(
    private val dataSource: AppFunctionDataSource,
    private val clock: Clock = Clock.systemDefaultZone()
) {

    /**
     * Completes today's habit whose title matches [habitName]. Matching ignores case and extra
     * spaces; an exact title wins, otherwise a single partial match is accepted
     * ("run" matches "Morning run"). Logging an already-completed habit is not an error.
     */
    suspend fun logHabit(habitName: String): LogHabitResult {
        val query = habitName.normalized()
        if (query.isEmpty()) return LogHabitResult.InvalidName

        val today = LocalDate.now(clock)
        val habits = dataSource.getHabits(today)
        val exact = habits.filter { it.title.normalized() == query }
        val matches = exact.ifEmpty {
            habits.filter { it.title.normalized().contains(query) || query.contains(it.title.normalized()) }
        }

        return when (matches.size) {
            0 -> LogHabitResult.NotFound(available = habits.map { it.title })
            1 -> {
                val habit = matches.single()
                if (habit.isCompleted) {
                    LogHabitResult.Logged(habit, alreadyCompleted = true)
                } else {
                    dataSource.markHabitCompleted(habit.id, today)
                    LogHabitResult.Logged(habit, alreadyCompleted = false)
                }
            }
            else -> LogHabitResult.Ambiguous(candidates = matches.map { it.title })
        }
    }

    /** Records today's mood (1–5) with an optional note of up to [MAX_NOTE_LENGTH] characters. */
    suspend fun recordMood(moodScore: Int, note: String?): RecordMoodResult {
        if (moodScore !in MIN_MOOD..MAX_MOOD) return RecordMoodResult.InvalidMood
        val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanNote != null && cleanNote.length > MAX_NOTE_LENGTH) return RecordMoodResult.NoteTooLong

        val today = LocalDate.now(clock)
        dataSource.recordMood(today, moodScore, cleanNote)
        return RecordMoodResult.Recorded(today, moodScore)
    }

    private fun String.normalized(): String = trim().lowercase().replace(WHITESPACE, " ")

    companion object {
        const val MIN_MOOD = 1
        const val MAX_MOOD = 5
        const val MAX_NOTE_LENGTH = 280
        private val WHITESPACE = Regex("""\s+""")
    }
}

sealed interface LogHabitResult {
    data class Logged(val habit: HabitSummary, val alreadyCompleted: Boolean) : LogHabitResult
    data class NotFound(val available: List<String>) : LogHabitResult
    data class Ambiguous(val candidates: List<String>) : LogHabitResult
    data object InvalidName : LogHabitResult
}

sealed interface RecordMoodResult {
    data class Recorded(val date: LocalDate, val moodScore: Int) : RecordMoodResult
    data object InvalidMood : RecordMoodResult
    data object NoteTooLong : RecordMoodResult
}
