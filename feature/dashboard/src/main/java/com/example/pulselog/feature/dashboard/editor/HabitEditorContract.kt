package com.example.pulselog.feature.dashboard.editor

import com.example.pulselog.core.model.common.AccentTone
import com.example.pulselog.core.model.habit.Frequency
import com.example.pulselog.core.model.habit.Goal
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.HabitDraft
import com.example.pulselog.core.model.habit.HabitError
import com.example.pulselog.core.model.habit.HabitGlyph

sealed interface HabitEditorUiState {
    data object Loading : HabitEditorUiState
    data class Ready(
        val draft: HabitDraft = defaultHabitDraft(),
        val isEditMode: Boolean = false,
        val errors: Set<HabitError> = emptySet(),
        val isSaving: Boolean = false,
    ) : HabitEditorUiState
}

fun defaultHabitDraft() = HabitDraft(
    id = null,
    title = "",
    description = "",
    category = HabitCategory.HEALTH,
    iconKey = HabitGlyph.FOCUS.name,
    accentColor = AccentTone.MINT.argb,
    frequency = Frequency.Daily,
    goal = Goal(target = 1, unit = ""),
    reminderMinuteOfDay = null,
    showOnWidget = true,
)

sealed interface HabitEditorEvent {
    data class TitleChanged(val value: String) : HabitEditorEvent
    data class DescriptionChanged(val value: String) : HabitEditorEvent
    data class CategoryChanged(val category: HabitCategory) : HabitEditorEvent
    data class GlyphChanged(val glyph: HabitGlyph) : HabitEditorEvent
    data class AccentChanged(val accent: AccentTone) : HabitEditorEvent
    data class FrequencyChanged(val frequency: Frequency) : HabitEditorEvent
    data class GoalTargetChanged(val target: Int) : HabitEditorEvent
    data class GoalUnitChanged(val unit: String) : HabitEditorEvent
    data class ReminderChanged(val minuteOfDay: Int?) : HabitEditorEvent
    data class ShowOnWidgetChanged(val show: Boolean) : HabitEditorEvent
    data object Save : HabitEditorEvent
    data class Archive(val note: String?) : HabitEditorEvent
    data object Delete : HabitEditorEvent
    data object Back : HabitEditorEvent
}

sealed interface HabitEditorEffect {
    data object NavigateBack : HabitEditorEffect
    data class Snackbar(val message: String) : HabitEditorEffect
}
