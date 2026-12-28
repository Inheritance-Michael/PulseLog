package com.example.pulselog.ui.settings

import com.example.pulselog.core.domain.repository.OnDeviceAiStatus
import com.example.pulselog.core.model.backup.StorageStats
import com.example.pulselog.core.model.perferences.HapticStrength
import com.example.pulselog.core.model.perferences.ThemeMode
import com.example.pulselog.core.model.perferences.UserPreferences
import java.time.DayOfWeek

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Ready(
        val preferences: UserPreferences,
        val storage: StorageStats,
        val aiStatus: OnDeviceAiStatus = OnDeviceAiStatus.UNAVAILABLE,
        val isBusy: Boolean = false,
    ) : SettingsUiState
}

sealed interface SettingsEvent {
    data class ThemeChanged(val theme: ThemeMode) : SettingsEvent
    data class HapticsChanged(val haptics: HapticStrength) : SettingsEvent
    data class FirstDayChanged(val day: DayOfWeek) : SettingsEvent
    data class AiReflectionsChanged(val enabled: Boolean) : SettingsEvent
    data class AutoSnapshotChanged(val enabled: Boolean, val minuteOfDay: Int, val folderUri: String?) : SettingsEvent
    data object WipeAll : SettingsEvent
}

sealed interface SettingsEffect {
    data class Message(val text: String) : SettingsEffect
    data object RestartApp : SettingsEffect
}
