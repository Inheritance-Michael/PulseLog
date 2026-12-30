package com.example.pulselog.feature.journal.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.usecase.DeleteJournalEntry
import com.example.pulselog.core.domain.usecase.ObserveJournalDays
import com.example.pulselog.core.domain.usecase.ObserveJournalEntries
import com.example.pulselog.core.domain.usecase.ObserveJournalTags
import com.example.pulselog.core.domain.usecase.SaveJournal
import com.example.pulselog.core.domain.usecase.util.SaveJournalResult
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalFilter
import com.example.pulselog.core.model.journal.JournalRules
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.feature.journal.state.JournalEvent
import com.example.pulselog.feature.journal.state.JournalUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

private data class JournalControls(
    val searchText: String = "",
    val selectedMood: MoodScore? = null,
    val selectedDay: LocalDate? = null,
    val showHeatmap: Boolean = false,
    val heatmapMonth: YearMonth,
)

private data class JournalComposer(
    val text: String = "",
    val mood: MoodScore = MoodScore.NEUTRAL,
    val tags: List<String> = emptyList(),
    val editing: JournalEntry? = null,
    val error: ContentError? = null,
    val isSaving: Boolean = false,
)

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val observeEntries: ObserveJournalEntries,
    observeTags: ObserveJournalTags,
    private val observeDays: ObserveJournalDays,
    private val saveJournal: SaveJournal,
    private val deleteJournalEntry: DeleteJournalEntry,
    private val clock: Clock,
) : ViewModel() {

    private val today = LocalDate.now(clock)
    private val controls = MutableStateFlow(JournalControls(heatmapMonth = YearMonth.from(today)))
    private val composer = MutableStateFlow(JournalComposer())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredEntries = controls.flatMapLatest { ctrl ->
        val filter = JournalFilter.parse(ctrl.searchText, ctrl.selectedMood)
        observeEntries(filter).map { list ->
            ctrl.selectedDay?.let { day -> list.filter { it.date == day } } ?: list
        }
    }

    private val totalCount = observeEntries(JournalFilter()).map { it.size }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val monthSummaries = controls
        .map { it.heatmapMonth }
        .flatMapLatest { month ->
            observeDays(DateWindow(month.atDay(1), month.atEndOfMonth()))
        }

    val uiState: StateFlow<JournalUiState> = combine(
        combine(controls, composer, filteredEntries) { ctrl, comp, entries -> Triple(ctrl, comp, entries) },
        combine(observeTags(), monthSummaries, totalCount) { tags, days, count -> Triple(tags, days, count) },
    ) { (ctrl, comp, entries), (tags, days, count) ->
        JournalUiState.Success(
            today = LocalDate.now(clock),
            searchText = ctrl.searchText,
            selectedMood = ctrl.selectedMood,
            selectedDay = ctrl.selectedDay,
            showHeatmap = ctrl.showHeatmap,
            heatmapMonth = ctrl.heatmapMonth,
            daySummaries = days,
            totalCount = count,
            entries = entries,
            availableTags = tags,
            composerText = comp.text,
            composerMood = comp.mood,
            composerTags = comp.tags,
            editingEntry = comp.editing,
            charCount = JournalRules.charCount(comp.text),
            maxChars = JournalRules.MAX_CONTENT_LENGTH,
            contentError = comp.error,
            isSaving = comp.isSaving,
        ) as JournalUiState
    }.catch { emit(JournalUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JournalUiState.Loading)

    fun onEvent(event: JournalEvent) {
        when (event) {
            is JournalEvent.SearchChanged -> controls.value = controls.value.copy(searchText = event.value)
            is JournalEvent.MoodFilterSelected -> controls.value = controls.value.copy(selectedMood = event.mood)
            is JournalEvent.DaySelected -> controls.value = controls.value.copy(selectedDay = event.date)
            JournalEvent.ToggleHeatmap -> controls.value = controls.value.copy(showHeatmap = !controls.value.showHeatmap)
            is JournalEvent.ChangeHeatmapMonth -> controls.value = controls.value.copy(
                heatmapMonth = controls.value.heatmapMonth.plusMonths(event.deltaMonths),
            )
            is JournalEvent.ComposerTextChanged -> {
                if (JournalRules.charCount(event.value) <= JournalRules.MAX_CONTENT_LENGTH) {
                    composer.value = composer.value.copy(text = event.value, error = null)
                }
            }
            is JournalEvent.ComposerMoodSelected -> composer.value = composer.value.copy(mood = event.mood)
            is JournalEvent.AddTag -> {
                val normalized = JournalRules.normalizeTag(event.raw) ?: return
                if (normalized !in composer.value.tags) {
                    composer.value = composer.value.copy(tags = composer.value.tags + normalized)
                }
            }
            is JournalEvent.RemoveTag -> {
                composer.value = composer.value.copy(tags = composer.value.tags - event.tag)
            }
            is JournalEvent.StartEdit -> {
                composer.value = JournalComposer(
                    text = event.entry.content,
                    mood = event.entry.mood,
                    tags = event.entry.tags,
                    editing = event.entry,
                )
            }
            JournalEvent.CancelEdit -> composer.value = JournalComposer()
            JournalEvent.SaveEntry -> save()
            is JournalEvent.DeleteEntry -> viewModelScope.launch {
                deleteJournalEntry(event.id)
                if (composer.value.editing?.id == event.id) {
                    composer.value = JournalComposer()
                }
            }
        }
    }

    private fun save() {
        val current = composer.value
        if (current.isSaving) return
        composer.value = current.copy(isSaving = true)
        viewModelScope.launch {
            when (val result = saveJournal(current.text, current.mood, current.tags, current.editing)) {
                is SaveJournalResult.Saved -> composer.value = JournalComposer()
                is SaveJournalResult.Invalid -> composer.value = current.copy(error = result.error, isSaving = false)
            }
        }
    }
}
