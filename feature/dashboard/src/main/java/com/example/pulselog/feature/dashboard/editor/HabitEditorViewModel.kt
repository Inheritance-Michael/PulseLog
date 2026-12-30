package com.example.pulselog.feature.dashboard.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.pulselog.core.domain.usecase.ArchiveHabit
import com.example.pulselog.core.domain.usecase.DeleteHabit
import com.example.pulselog.core.domain.usecase.GetHabit
import com.example.pulselog.core.domain.usecase.SaveHabit
import com.example.pulselog.core.domain.usecase.util.SaveHabitResult
import com.example.pulselog.core.model.habit.HabitDraft
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHabit: GetHabit,
    private val saveHabit: SaveHabit,
    private val archiveHabit: ArchiveHabit,
    private val deleteHabit: DeleteHabit,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<HabitEditorRoute>()
    private val habitId: String? = route.habitId

    private val _uiState = MutableStateFlow<HabitEditorUiState>(
        if (habitId == null) HabitEditorUiState.Ready() else HabitEditorUiState.Loading,
    )
    val uiState: StateFlow<HabitEditorUiState> = _uiState.asStateFlow()

    private val _effects = Channel<HabitEditorEffect>(Channel.BUFFERED)
    val effects: Flow<HabitEditorEffect> = _effects.receiveAsFlow()

    init {
        if (habitId != null) {
            viewModelScope.launch {
                val habit = getHabit(habitId)
                if (habit == null) {
                    _effects.send(HabitEditorEffect.Snackbar("Habit not found"))
                    _effects.send(HabitEditorEffect.NavigateBack)
                } else {
                    _uiState.value = HabitEditorUiState.Ready(
                        draft = HabitDraft(
                            id = habit.id,
                            title = habit.title,
                            description = habit.description,
                            category = habit.category,
                            iconKey = habit.iconKey,
                            accentColor = habit.accentColor,
                            frequency = habit.frequency,
                            goal = habit.goal,
                            reminderMinuteOfDay = habit.reminderMinuteOfDay,
                            showOnWidget = habit.showOnWidget,
                        ),
                        isEditMode = true,
                    )
                }
            }
        }
    }

    private fun updateDraft(transform: (HabitDraft) -> HabitDraft) {
        _uiState.update { state ->
            if (state is HabitEditorUiState.Ready) {
                state.copy(draft = transform(state.draft), errors = emptySet())
            } else {
                state
            }
        }
    }

    fun onEvent(event: HabitEditorEvent) {
        when (event) {
            is HabitEditorEvent.TitleChanged -> updateDraft { it.copy(title = event.value) }
            is HabitEditorEvent.DescriptionChanged -> updateDraft { it.copy(description = event.value) }
            is HabitEditorEvent.CategoryChanged -> updateDraft { it.copy(category = event.category) }
            is HabitEditorEvent.GlyphChanged -> updateDraft { it.copy(iconKey = event.glyph.name) }
            is HabitEditorEvent.AccentChanged -> updateDraft { it.copy(accentColor = event.accent.argb) }
            is HabitEditorEvent.FrequencyChanged -> updateDraft { it.copy(frequency = event.frequency) }
            is HabitEditorEvent.GoalTargetChanged -> updateDraft {
                it.copy(goal = it.goal.copy(target = event.target.coerceAtLeast(1)))
            }
            is HabitEditorEvent.GoalUnitChanged -> updateDraft {
                it.copy(goal = it.goal.copy(unit = event.unit))
            }
            is HabitEditorEvent.ReminderChanged -> updateDraft {
                it.copy(reminderMinuteOfDay = event.minuteOfDay)
            }
            is HabitEditorEvent.ShowOnWidgetChanged -> updateDraft {
                it.copy(showOnWidget = event.show)
            }
            HabitEditorEvent.Save -> save()
            is HabitEditorEvent.Archive -> archive(event.note)
            HabitEditorEvent.Delete -> delete()
            HabitEditorEvent.Back -> viewModelScope.launch {
                _effects.send(HabitEditorEffect.NavigateBack)
            }
        }
    }

    private fun save() {
        val current = _uiState.value as? HabitEditorUiState.Ready ?: return
        if (current.isSaving) return
        _uiState.value = current.copy(isSaving = true)
        viewModelScope.launch {
            when (val result = saveHabit(current.draft)) {
                is SaveHabitResult.Saved -> {
                    _effects.send(HabitEditorEffect.NavigateBack)
                }
                is SaveHabitResult.Invalid -> {
                    _uiState.update { state ->
                        if (state is HabitEditorUiState.Ready) {
                            state.copy(errors = result.error, isSaving = false)
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    private fun archive(note: String?) {
        val id = habitId ?: return
        viewModelScope.launch {
            archiveHabit(id, note)
            _effects.send(HabitEditorEffect.NavigateBack)
        }
    }

    private fun delete() {
        val id = habitId ?: return
        viewModelScope.launch {
            deleteHabit(id)
            _effects.send(HabitEditorEffect.NavigateBack)
        }
    }
}
