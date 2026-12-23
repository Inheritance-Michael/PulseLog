package com.example.pulselog.core.ui

import androidx.annotation.DrawableRes
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.HabitGlyph

@DrawableRes
fun HabitGlyph.iconRes(): Int = when (this) {
    HabitGlyph.YOGA -> R.drawable.ic_self_improvement
    HabitGlyph.STRETCH -> R.drawable.ic_accessibility_new
    HabitGlyph.WATER -> R.drawable.ic_water_drop
    HabitGlyph.BOOK -> R.drawable.ic_menu_book
    HabitGlyph.FOCUS -> R.drawable.ic_bolt
    HabitGlyph.CODE -> R.drawable.ic_code
    HabitGlyph.TIMER -> R.drawable.ic_timer
    HabitGlyph.SUNRISE -> R.drawable.ic_wb_twilight
    HabitGlyph.MOON -> R.drawable.ic_bedtime
    HabitGlyph.SNOWFLAKE -> R.drawable.ic_ac_unit
    HabitGlyph.JOURNAL -> R.drawable.edit_note
}

// Habit.iconKey is a String in the DB; unknown keys fall back instead of crashing
fun glyphOf(iconKey: String): HabitGlyph =
    HabitGlyph.entries.firstOrNull { it.name == iconKey } ?: HabitGlyph.FOCUS

fun HabitCategory.label(): String = when (this) {
    HabitCategory.HEALTH -> "Health"
    HabitCategory.PRODUCTIVITY -> "Focus"
    HabitCategory.MINDFULNESS -> "Mind"
    HabitCategory.LIFESTYLE -> "Lifestyle"
}