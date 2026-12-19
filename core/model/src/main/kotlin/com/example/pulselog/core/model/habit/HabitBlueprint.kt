package com.example.pulselog.core.model.habit

import com.example.pulselog.core.model.common.AccentTone

data class HabitBlueprint(
    val title: String, val description: String, val category: HabitCategory,
    val glyph: HabitGlyph, val accent: AccentTone, val frequency: Frequency, val goal: Goal,
)