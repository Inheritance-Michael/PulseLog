package com.example.pulselog.core.ai.testing

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.domain.repository.JournalRepository
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitLog
import com.example.pulselog.core.model.habit.HabitWithProgress
import com.example.pulselog.core.model.insight.HabitMoodStat
import com.example.pulselog.core.model.insight.MoodBaseline
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.model.journal.JournalDaySummary
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalFilter
import com.example.pulselog.core.model.perferences.UserPreferences
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** In-memory fakes of the domain repositories; only what the AI code and its use cases call is implemented. */

class FakeHabitRepository(habits: List<Habit> = emptyList()) : HabitRepository {
    val habits = MutableStateFlow(habits)
    /** Completed (habitId, date) pairs. */
    val completions = mutableSetOf<Pair<String, LocalDate>>()

    override fun observeActiveHabits(): Flow<List<Habit>> = habits.map { list -> list.filter { it.archivedAt == null } }
    override suspend fun getHabit(id: String): Habit? = habits.value.firstOrNull { it.id == id }
    override suspend fun isCompleted(habitId: String, date: LocalDate) = (habitId to date) in completions
    override suspend fun setProgress(habitId: String, date: LocalDate, progress: Int) {
        if (progress > 0) completions += habitId to date
    }

    override fun observeArchivedHabits(): Flow<List<Habit>> = unused()
    override fun observeToday(date: LocalDate): Flow<List<HabitWithProgress>> = unused()
    override suspend fun saveHabit(habit: Habit) = unused()
    override suspend fun toggleCompletion(habitId: String, date: LocalDate) = unused()
    override suspend fun archive(id: String, note: String?) = unused()
    override suspend fun restore(id: String) = unused()
    override suspend fun delete(id: String) = unused()
    override suspend fun nextSortOrder(): Int = unused()
    override suspend fun reorder(orderedIds: List<String>) = unused()
    override fun observeArchivedCompletedDays(): Flow<Map<String, Set<LocalDate>>> = unused()
    override fun observeLogs(habitId: String): Flow<List<HabitLog>> = unused()
}

class FakeJournalRepository(entries: List<JournalEntry> = emptyList()) : JournalRepository {
    val entries = entries.toMutableList()

    override suspend fun save(entry: JournalEntry) {
        entries.removeAll { it.id == entry.id }
        entries += entry
    }
    override suspend fun getEntries(window: DateWindow): List<JournalEntry> =
        entries.filter { !it.date.isBefore(window.from) && !it.date.isAfter(window.to) }

    override fun observeEntries(tag: String?): Flow<List<JournalEntry>> = unused()
    override fun observeTags(): Flow<List<String>> = unused()
    override fun observeDaySummaries(from: LocalDate, to: LocalDate): Flow<List<JournalDaySummary>> = unused()
    override suspend fun delete(id: String) = unused()
    override fun observeEntries(filter: JournalFilter): Flow<List<JournalEntry>> = unused()
}

class FakeInsightsRepository(
    private val completedDays: Set<LocalDate>,
    private val completedCounts: Map<String, Int>
) : InsightsRepository {
    val saved = mutableListOf<WeeklyInsight>()

    override fun observeAnyCompletedDays(): Flow<Set<LocalDate>> = flowOf(completedDays)
    override fun observeCompletedCounts(window: DateWindow): Flow<Map<String, Int>> = flowOf(completedCounts)
    override suspend fun saveInsight(insight: WeeklyInsight) {
        saved += insight
    }

    override fun observeDayCompletions(window: DateWindow): Flow<Map<LocalDate, Int>> = unused()
    override fun observeTotalCompleted(): Flow<Int> = unused()
    override fun observeHabitMoodStats(window: DateWindow): Flow<List<HabitMoodStat>> = unused()
    override fun observeMoodBaseline(window: DateWindow): Flow<MoodBaseline> = unused()
    override fun observeLatestInsight(): Flow<WeeklyInsight?> = unused()
}

class FakePreferencesRepository(
    var aiEnabled: Boolean = true,
    var error: Exception? = null
) : PreferencesRepository {
    override val preferences: Flow<UserPreferences> = flow {
        error?.let { throw it }
        emit(UserPreferences(aiReflectionsEnabled = aiEnabled))
    }
    override suspend fun update(transform: (UserPreferences) -> UserPreferences) = Unit
    override suspend fun reset() = Unit
}

private fun unused(): Nothing = throw UnsupportedOperationException("Not used by these tests")
