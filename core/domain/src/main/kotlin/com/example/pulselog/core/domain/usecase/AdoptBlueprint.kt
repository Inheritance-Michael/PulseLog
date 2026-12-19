package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.model.habit.HabitBlueprint
import com.example.pulselog.core.model.habit.HabitDraft
import javax.inject.Inject

class AdoptBlueprint @Inject constructor(
    private val save: SaveHabit
) {
    suspend operator fun invoke(b: HabitBlueprint) = save(
        HabitDraft(
            id = null, title = b.title, description = b.description, category = b.category,
            iconKey = b.glyph.name, accentColor = b.accent.argb, frequency = b.frequency,
            goal = b.goal, reminderMinuteOfDay = null, showOnWidget = false,
        )
    )
}