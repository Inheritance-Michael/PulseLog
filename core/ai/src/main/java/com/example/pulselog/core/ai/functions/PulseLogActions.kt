package com.example.pulselog.core.ai.functions

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.usecase.LogHabit
import com.example.pulselog.core.domain.usecase.SaveJournal
import com.example.pulselog.core.domain.usecase.util.LogHabitResult
import com.example.pulselog.core.domain.usecase.util.SaveJournalResult
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.MoodScore
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Behaviour behind the assistant actions. Resolves what the assistant said into calls to the
 * existing [LogHabit] and [SaveJournal] use cases, which own the actual rules and writes.
 * Free of Android and AppFunctions types so it is fully unit-testable; [BasePulseLogAppFunctionService]
 * only maps the outcomes to the platform.
 */
class PulseLogActions @Inject constructor(
    private val habits: HabitRepository,
    private val logHabitUseCase: LogHabit,
    private val saveJournal: SaveJournal,
    private val clock: Clock
) {

    /**
     * Completes today's active habit whose title matches [habitName]. Matching ignores case and
     * extra spaces; an exact title wins, otherwise a single partial match is accepted
     * ("run" matches "Morning Run"). Logging an already-completed habit is not an error.
     */
    suspend fun logHabit(habitName: String): LogHabitOutcome {
        val query = habitName.normalized()
        if (query.isEmpty()) return LogHabitOutcome.InvalidName

        val active = habits.observeActiveHabits().first()
        val exact = active.filter { it.title.normalized() == query }
        val matches = exact.ifEmpty {
            active.filter { it.title.normalized().contains(query) || query.contains(it.title.normalized()) }
        }
        if (matches.size > 1) return LogHabitOutcome.Ambiguous(candidates = matches.map { it.title })
        val habit = matches.singleOrNull() ?: return LogHabitOutcome.NotFound(available = active.map { it.title })

        return when (logHabitUseCase(habit.id)) {
            LogHabitResult.Logged -> LogHabitOutcome.Logged(habit.id, habit.title, alreadyCompleted = false)
            LogHabitResult.AlreadyDone -> LogHabitOutcome.Logged(habit.id, habit.title, alreadyCompleted = true)
            // Archived or deleted between the lookup and the write.
            LogHabitResult.NotFound -> LogHabitOutcome.NotFound(available = active.map { it.title } - habit.title)
        }
    }

    /**
     * Records today's mood (1–5) as a journal entry through [SaveJournal]. Without a note,
     * [DEFAULT_MOOD_NOTE] is saved, since journal entries can't be blank.
     */
    suspend fun recordMood(moodScore: Int, note: String?): RecordMoodOutcome {
        if (moodScore !in MIN_MOOD..MAX_MOOD) return RecordMoodOutcome.InvalidMood
        val text = note?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_MOOD_NOTE

        return when (val result = saveJournal(text, MoodScore.fromValue(moodScore), rawTags = emptyList())) {
            is SaveJournalResult.Saved -> RecordMoodOutcome.Recorded(result.id, LocalDate.now(clock), moodScore)
            is SaveJournalResult.Invalid -> RecordMoodOutcome.NoteRejected(result.error)
        }
    }

    private fun String.normalized(): String = trim().lowercase().replace(WHITESPACE, " ")

    companion object {
        const val MIN_MOOD = 1
        const val MAX_MOOD = 5
        const val DEFAULT_MOOD_NOTE = "Mood check-in"
        private val WHITESPACE = Regex("""\s+""")
    }
}

sealed interface LogHabitOutcome {
    data class Logged(val habitId: String, val habitTitle: String, val alreadyCompleted: Boolean) : LogHabitOutcome
    data class NotFound(val available: List<String>) : LogHabitOutcome
    data class Ambiguous(val candidates: List<String>) : LogHabitOutcome
    data object InvalidName : LogHabitOutcome
}

sealed interface RecordMoodOutcome {
    data class Recorded(val entryId: String, val date: LocalDate, val moodScore: Int) : RecordMoodOutcome
    data object InvalidMood : RecordMoodOutcome
    data class NoteRejected(val reason: ContentError) : RecordMoodOutcome
}
