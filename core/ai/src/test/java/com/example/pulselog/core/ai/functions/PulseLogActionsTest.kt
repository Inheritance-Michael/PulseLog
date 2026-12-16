package com.example.pulselog.core.ai.functions

import com.example.pulselog.core.ai.FIXED_CLOCK
import com.example.pulselog.core.ai.TODAY
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PulseLogActionsTest {

    private class FakeDataSource(var habits: List<HabitSummary>) : AppFunctionDataSource {
        val completed = mutableListOf<Pair<String, LocalDate>>()
        val moods = mutableListOf<Triple<LocalDate, Int, String?>>()

        override suspend fun getHabits(date: LocalDate) = habits
        override suspend fun markHabitCompleted(habitId: String, date: LocalDate) {
            completed += habitId to date
        }
        override suspend fun recordMood(date: LocalDate, moodScore: Int, note: String?) {
            moods += Triple(date, moodScore, note)
        }
    }

    private val run = HabitSummary("1", "Morning Run", isCompleted = false)
    private val read = HabitSummary("2", "Read 20 pages", isCompleted = true)
    private val runEvening = HabitSummary("3", "Evening run", isCompleted = false)

    private val data = FakeDataSource(listOf(run, read))
    private val actions = PulseLogActions(data, FIXED_CLOCK)

    @Test
    fun `logs exact match ignoring case and spaces`() = runTest {
        val result = actions.logHabit("  morning   RUN ")

        assertEquals(LogHabitResult.Logged(run, alreadyCompleted = false), result)
        assertEquals(listOf("1" to TODAY), data.completed)
    }

    @Test
    fun `logs single partial match`() = runTest {
        assertEquals(LogHabitResult.Logged(run, alreadyCompleted = false), actions.logHabit("run"))
    }

    @Test
    fun `query containing the title also matches`() = runTest {
        assertEquals(LogHabitResult.Logged(run, alreadyCompleted = false), actions.logHabit("my morning run habit"))
    }

    @Test
    fun `already completed habit is reported without writing again`() = runTest {
        assertEquals(LogHabitResult.Logged(read, alreadyCompleted = true), actions.logHabit("read 20 pages"))
        assertTrue(data.completed.isEmpty())
    }

    @Test
    fun `several partial matches are ambiguous and nothing is written`() = runTest {
        data.habits = listOf(run, runEvening)

        assertEquals(LogHabitResult.Ambiguous(listOf("Morning Run", "Evening run")), actions.logHabit("run"))
        assertTrue(data.completed.isEmpty())
    }

    @Test
    fun `exact match wins over partial matches`() = runTest {
        val plainRun = HabitSummary("4", "Run", isCompleted = false)
        data.habits = listOf(run, runEvening, plainRun)

        assertEquals(LogHabitResult.Logged(plainRun, alreadyCompleted = false), actions.logHabit("run"))
    }

    @Test
    fun `unknown and blank names are rejected`() = runTest {
        assertEquals(LogHabitResult.NotFound(listOf("Morning Run", "Read 20 pages")), actions.logHabit("swim"))
        assertEquals(LogHabitResult.InvalidName, actions.logHabit("   "))
        assertTrue(data.completed.isEmpty())
    }

    @Test
    fun `records mood with trimmed note`() = runTest {
        assertEquals(RecordMoodResult.Recorded(TODAY, 4), actions.recordMood(4, "  Good run today  "))
        assertEquals(listOf(Triple(TODAY, 4, "Good run today")), data.moods)
    }

    @Test
    fun `blank note is stored as no note`() = runTest {
        actions.recordMood(3, "   ")

        assertEquals(listOf(Triple(TODAY, 3, null)), data.moods)
    }

    @Test
    fun `invalid mood and long note are rejected without writing`() = runTest {
        assertEquals(RecordMoodResult.InvalidMood, actions.recordMood(0, null))
        assertEquals(RecordMoodResult.InvalidMood, actions.recordMood(6, null))
        assertEquals(RecordMoodResult.NoteTooLong, actions.recordMood(3, "x".repeat(281)))
        assertEquals(RecordMoodResult.Recorded(TODAY, 3), actions.recordMood(3, "x".repeat(280)))
        assertEquals(1, data.moods.size)
    }
}
