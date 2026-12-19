package com.example.pulselog.core.model.backup

import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitLog
import com.example.pulselog.core.model.journal.JournalEntry
import java.time.Instant

data class ExportData(
    val exportedAt: Instant,
    val habits: List<Habit>,
    val logs: List<HabitLog>,
    val entries: List<JournalEntry>
)
