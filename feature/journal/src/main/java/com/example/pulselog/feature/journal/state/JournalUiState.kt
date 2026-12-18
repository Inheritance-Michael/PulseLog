package com.example.pulselog.feature.journal.state

import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.JournalDaySummary
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalRules
import com.example.pulselog.core.model.journal.MoodScore
import java.time.LocalDate
import java.time.YearMonth

sealed interface JournalUiState {
    data object Loading : JournalUiState
    data object Error : JournalUiState
    data class Success(
        val today: LocalDate,
        val searchText: String = "",
        val selectedMood: MoodScore? = null,
        val selectedDay: LocalDate? = null,
        val showHeatmap: Boolean = false,
        val heatmapMonth: YearMonth,
        val daySummaries: List<JournalDaySummary> = emptyList(),
        val totalCount: Int = 0,
        val entries: List<JournalEntry> = emptyList(),
        val availableTags: List<String> = emptyList(),
        val composerText: String = "",
        val composerMood: MoodScore = MoodScore.NEUTRAL,
        val composerTags: List<String> = emptyList(),
        val editingEntry: JournalEntry? = null,
        val charCount: Int = 0,
        val maxChars: Int = JournalRules.MAX_CONTENT_LENGTH,
        val contentError: ContentError? = null,
        val isSaving: Boolean = false,
    ) : JournalUiState
}

sealed interface JournalEvent {
    data class SearchChanged(val value: String) : JournalEvent
    data class MoodFilterSelected(val mood: MoodScore?) : JournalEvent
    data class DaySelected(val date: LocalDate?) : JournalEvent
    data object ToggleHeatmap : JournalEvent
    data class ChangeHeatmapMonth(val deltaMonths: Long) : JournalEvent
    data class ComposerTextChanged(val value: String) : JournalEvent
    data class ComposerMoodSelected(val mood: MoodScore) : JournalEvent
    data class AddTag(val raw: String) : JournalEvent
    data class RemoveTag(val tag: String) : JournalEvent
    data class StartEdit(val entry: JournalEntry) : JournalEvent
    data object CancelEdit : JournalEvent
    data object SaveEntry : JournalEvent
    data class DeleteEntry(val id: String) : JournalEvent
}
