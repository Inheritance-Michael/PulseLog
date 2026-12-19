package com.example.pulselog.core.model.habit

object HabitRules {
    const val MAX_TITLE = 50       // the "24/50" counter on the New Habit screen
    const val MAX_DESCRIPTION = 140

    fun validate(d: HabitDraft): Set<HabitError> = buildSet {
        val title = d.title.trim()
        if (title.isEmpty()) add(HabitError.TITLE_BLANK)
        if (title.length > MAX_TITLE) add(HabitError.TITLE_TOO_LONG)
        if (d.description.trim().length > MAX_DESCRIPTION) add(HabitError.DESCRIPTION_TOO_LONG)
        if (d.goal.target < 1) add(HabitError.INVALID_GOAL)
        when (val f = d.frequency) {
            Frequency.Daily -> Unit
            is Frequency.TimesPerWeek -> if (f.times !in 1..7) add(HabitError.INVALID_WEEKLY_TARGET)
            is Frequency.SpecificDays -> if (f.days.isEmpty()) add(HabitError.NO_DAYS_SELECTED)
        }
    }
}