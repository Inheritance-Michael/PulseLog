package com.example.pulselog.core.model.models

import com.example.pulselog.core.model.util.DateWindow

data class InsightInput(
    val window: DateWindow,
    val adherence: List<HabitAdherence>,
    val entries: List<JournalEntry>,
    val streak: Streak,
)
