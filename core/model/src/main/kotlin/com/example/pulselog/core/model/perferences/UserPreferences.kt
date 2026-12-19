package com.example.pulselog.core.model.perferences

import com.example.pulselog.core.model.insight.InsightsOverview
import java.time.DayOfWeek
import java.time.Instant

data class UserPreferences(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val haptics: HapticStrength = HapticStrength.MEDIUM,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val aiReflectionsEnabled: Boolean = true,
    val autoSnapshotEnabled: Boolean = false,
    val autoSnapshotMinuteOfDay: Int = 3 * 60,
    val backupFolderUri: String? = null,
    val lastSnapshotAt: Instant? = null
)
