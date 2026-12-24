package com.example.pulselog.core.ai.functions

import com.example.pulselog.core.ai.testing.FIXED_CLOCK
import com.example.pulselog.core.ai.testing.FakeHabitRepository
import com.example.pulselog.core.ai.testing.FakeJournalRepository
import com.example.pulselog.core.ai.testing.TODAY
import com.example.pulselog.core.ai.testing.habit
import com.example.pulselog.core.domain.usecase.LogHabit
import com.example.pulselog.core.domain.usecase.SaveJournal
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.MoodScore
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Runs against the real LogHabit and SaveJournal use cases over in-memory repositories. */
class PulseLogActionsTest {

    private val habits = FakeHabitRepository(
        listOf(
            habit("1", "Morning Run"),
            habit("2", "Read 20 pages"),
            habit("9", "Old habit", archivedAt = Instant.parse("2026-06-01T00:00:00Z"))
        )
    )
    private val journal = FakeJournalRepository()
    private val actions = PulseLogActions(
        habits = habits,
        logHabitUseCase = LogHabit(habits, FIXED_CLOCK),
        saveJournal = SaveJournal(journal, FIXED_CLOCK),
        clock = FIXED_CLOCK
    )

    // --- logHabit ---

    @Test
    fun `logs exact match ignoring case and spaces`() = runTest {
        assertEquals(LogHabitOutcome.Logged("1", "Morning Run", alreadyCompleted = false), actions.logHabit("  morning   RUN "))
        assertEquals(setOf("1" to TODAY), habits.completions)
    }

    @Test
    fun `logs a single partial match either way round`() = runTest {
        assertEquals(LogHabitOutcome.Logged("1", "Morning Run", false), actions.logHabit("run"))
        assertEquals(LogHabitOutcome.Logged("2", "Read 20 pages", false), actions.logHabit("my read 20 pages habit"))
    }

    @Test
    fun `already completed is reported by the use case without a second write`() = runTest {
        habits.completions += "2" to TODAY

        assertEquals(LogHabitOutcome.Logged("2", "Read 20 pages", alreadyCompleted = true), actions.logHabit("read"))
        assertEquals(setOf("2" to TODAY), habits.completions)
    }

    @Test
    fun `several partial matches are ambiguous and nothing is written`() = runTest {
        habits.habits.value = habits.habits.value + habit("3", "Evening run")

        assertEquals(LogHabitOutcome.Ambiguous(listOf("Morning Run", "Evening run")), actions.logHabit("run"))
        assertTrue(habits.completions.isEmpty())
    }

    @Test
    fun `exact match wins over partial matches`() = runTest {
        habits.habits.value = habits.habits.value + habit("3", "Evening run") + habit("4", "Run")

        assertEquals(LogHabitOutcome.Logged("4", "Run", false), actions.logHabit("run"))
    }

    @Test
    fun `archived, unknown and blank names are rejected`() = runTest {
        assertEquals(LogHabitOutcome.NotFound(listOf("Morning Run", "Read 20 pages")), actions.logHabit("old habit"))
        assertEquals(LogHabitOutcome.NotFound(listOf("Morning Run", "Read 20 pages")), actions.logHabit("swim"))
        assertEquals(LogHabitOutcome.InvalidName, actions.logHabit("   "))
        assertTrue(habits.completions.isEmpty())
    }

    // --- recordMood ---

    @Test
    fun `records mood with trimmed note as today's journal entry`() = runTest {
        val outcome = actions.recordMood(4, "  Good run today  ")

        val saved = journal.entries.single()
        assertEquals(RecordMoodOutcome.Recorded(saved.id, TODAY, 4), outcome)
        assertEquals("Good run today", saved.content)
        assertEquals(MoodScore.HIGH, saved.mood)
        assertEquals(TODAY, saved.date)
    }

    @Test
    fun `missing or blank note saves the default text`() = runTest {
        actions.recordMood(3, null)
        actions.recordMood(5, "   ")

        assertEquals(List(2) { PulseLogActions.DEFAULT_MOOD_NOTE }, journal.entries.map { it.content })
    }

    @Test
    fun `invalid mood is rejected without writing`() = runTest {
        assertEquals(RecordMoodOutcome.InvalidMood, actions.recordMood(0, null))
        assertEquals(RecordMoodOutcome.InvalidMood, actions.recordMood(6, null))
        assertTrue(journal.entries.isEmpty())
    }

    @Test
    fun `note over the journal limit is rejected by SaveJournal`() = runTest {
        assertEquals(RecordMoodOutcome.NoteRejected(ContentError.TOO_LONG), actions.recordMood(3, "x".repeat(241)))
        assertTrue(journal.entries.isEmpty())
        assertTrue(actions.recordMood(3, "x".repeat(240)) is RecordMoodOutcome.Recorded)
    }
}
