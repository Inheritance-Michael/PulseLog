package com.example.pulselog.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.repository.AiAvailability
import com.example.pulselog.core.domain.repository.OnDeviceAiStatus
import com.example.pulselog.core.domain.usecase.CreateSnapshot
import com.example.pulselog.core.domain.usecase.Export
import com.example.pulselog.core.domain.usecase.ObservePreferences
import com.example.pulselog.core.domain.usecase.ObserveStorageStats
import com.example.pulselog.core.domain.usecase.RestoreSnapshot
import com.example.pulselog.core.domain.usecase.UpdateAutoSnapshot
import com.example.pulselog.core.domain.usecase.UpdatePreferences
import com.example.pulselog.core.domain.usecase.WipeAllData
import com.example.pulselog.core.model.backup.ExportFormat
import com.example.pulselog.core.model.backup.RejectReason
import com.example.pulselog.core.model.backup.RestoreResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observePreferences: ObservePreferences,
    observeStorageStats: ObserveStorageStats,
    private val aiAvailability: AiAvailability,
    private val updatePreferences: UpdatePreferences,
    private val updateAutoSnapshot: UpdateAutoSnapshot,
    private val createSnapshot: CreateSnapshot,
    private val restoreSnapshot: RestoreSnapshot,
    private val export: Export,
    private val wipeAllData: WipeAllData,
) : ViewModel() {

    private val isBusy = MutableStateFlow(false)
    private val aiStatus = MutableStateFlow(OnDeviceAiStatus.UNAVAILABLE)

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            aiStatus.value = runCatching { aiAvailability.status() }
                .getOrDefault(OnDeviceAiStatus.UNAVAILABLE)
        }
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        observePreferences(),
        observeStorageStats(),
        aiStatus,
        isBusy,
    ) { prefs, stats, status, busy ->
        SettingsUiState.Ready(
            preferences = prefs,
            storage = stats,
            aiStatus = status,
            isBusy = busy,
        ) as SettingsUiState
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState.Loading)

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.ThemeChanged -> viewModelScope.launch {
                updatePreferences { it.copy(theme = event.theme) }
            }
            is SettingsEvent.HapticsChanged -> viewModelScope.launch {
                updatePreferences { it.copy(haptics = event.haptics) }
            }
            is SettingsEvent.FirstDayChanged -> viewModelScope.launch {
                updatePreferences { it.copy(firstDayOfWeek = event.day) }
            }
            is SettingsEvent.AiReflectionsChanged -> viewModelScope.launch {
                updatePreferences { it.copy(aiReflectionsEnabled = event.enabled) }
            }
            is SettingsEvent.AutoSnapshotChanged -> viewModelScope.launch {
                updatePreferences { it.copy(backupFolderUri = event.folderUri ?: it.backupFolderUri) }
                updateAutoSnapshot(event.enabled, event.minuteOfDay)
            }
            SettingsEvent.WipeAll -> viewModelScope.launch {
                isBusy.value = true
                runCatching { wipeAllData() }
                    .onSuccess { _effects.send(SettingsEffect.RestartApp) }
                    .onFailure {
                        isBusy.value = false
                        _effects.send(SettingsEffect.Message("Could not wipe local data."))
                    }
            }
        }
    }

    fun writeSnapshot(out: OutputStream) {
        viewModelScope.launch {
            isBusy.value = true
            runCatching { out.use { createSnapshot(it) } }
                .onSuccess { _effects.send(SettingsEffect.Message("Local snapshot created.")) }
                .onFailure { _effects.send(SettingsEffect.Message("Snapshot failed.")) }
            isBusy.value = false
        }
    }

    fun restoreFrom(input: InputStream) {
        viewModelScope.launch {
            isBusy.value = true
            val result = runCatching { input.use { restoreSnapshot(it) } }.getOrNull()
            isBusy.value = false
            when (result) {
                RestoreResult.RestartRequired -> _effects.send(SettingsEffect.RestartApp)
                is RestoreResult.Rejected -> {
                    val reason = when (result.reason) {
                        RejectReason.NOT_A_DATABASE -> "The selected file is not a valid SQLite database."
                        RejectReason.CORRUPT -> "The backup file failed integrity checks."
                        RejectReason.MISSING_TABLES -> "The backup file is missing PulseLog tables."
                        RejectReason.NEWER_THAN_APP -> "This backup was created by a newer app version."
                    }
                    _effects.send(SettingsEffect.Message(reason))
                }
                null -> _effects.send(SettingsEffect.Message("Could not read backup file."))
            }
        }
    }

    fun exportData(format: ExportFormat, out: OutputStream) {
        viewModelScope.launch {
            isBusy.value = true
            runCatching { out.use { export(format, it) } }
                .onSuccess { _effects.send(SettingsEffect.Message("Exported ${format.name} file.")) }
                .onFailure { _effects.send(SettingsEffect.Message("Export failed.")) }
            isBusy.value = false
        }
    }
}
