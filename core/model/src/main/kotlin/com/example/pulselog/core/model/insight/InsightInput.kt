package com.example.pulselog.core.model.insight

import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Streak
import com.example.pulselog.core.model.journal.JournalEntry

data class InsightInput(
    val window: DateWindow,
    val adherence: List<HabitAdherence>,
    val entries: List<JournalEntry>,
    val streak: Streak,
)
