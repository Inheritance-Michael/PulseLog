package com.example.pulselog.ui.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.usecase.CompactDatabase
import com.example.pulselog.core.domain.usecase.DeleteHabit
import com.example.pulselog.core.domain.usecase.Export
import com.example.pulselog.core.domain.usecase.ObserveArchivedHabits
import com.example.pulselog.core.domain.usecase.ObserveHabitLogs
import com.example.pulselog.core.domain.usecase.RestoreHabit
import com.example.pulselog.core.model.backup.ExportFormat
import com.example.pulselog.core.model.habit.HabitCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.OutputStream
import javax.inject.Inject

@HiltViewModel
class ArchiveViewModel @Inject constructor(
    observeArchivedHabits: ObserveArchivedHabits,
    private val observeHabitLogs: ObserveHabitLogs,
    private val restoreHabit: RestoreHabit,
    private val deleteHabit: DeleteHabit,
    private val compactDatabase: CompactDatabase,
    private val export: Export,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<HabitCategory?>(null)
    private val logsTarget = MutableStateFlow<Pair<String, String>?>(null)

    private val _effects = Channel<ArchiveEffect>(Channel.BUFFERED)
    val effects: Flow<ArchiveEffect> = _effects.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val logsFlow = logsTarget.flatMapLatest { target ->
        if (target == null) flowOf(emptyList()) else observeHabitLogs(target.first)
    }

    val uiState: StateFlow<ArchiveUiState> = combine(
        observeArchivedHabits(),
        query,
        selectedCategory,
        logsTarget,
        logsFlow,
    ) { all, q, cat, target, logs ->
        val filtered = all.filter { item ->
            item.matches(q) && (cat == null || item.habit.category == cat)
        }
        ArchiveUiState.Success(
            items = filtered,
            totalArchived = all.size,
            totalCheckIns = all.sumOf { it.totalSessions },
            query = q,
            selectedCategory = cat,
            categories = all.map { it.habit.category }.distinct(),
            logsSheetHabitTitle = target?.second,
            logs = logs,
        ) as ArchiveUiState
    }.catch { emit(ArchiveUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArchiveUiState.Loading)

    fun onEvent(event: ArchiveEvent) {
        when (event) {
            is ArchiveEvent.QueryChanged -> query.value = event.query
            is ArchiveEvent.CategorySelected -> selectedCategory.value = event.category
            is ArchiveEvent.Restore -> viewModelScope.launch {
                restoreHabit(event.habitId)
                _effects.send(ArchiveEffect.Message("Restored to Today"))
            }
            is ArchiveEvent.Delete -> viewModelScope.launch {
                deleteHabit(event.habitId)
                _effects.send(ArchiveEffect.Message("Habit deleted"))
            }
            is ArchiveEvent.OpenLogs -> logsTarget.value = event.habitId to event.title
            ArchiveEvent.CloseLogs -> logsTarget.value = null
            ArchiveEvent.CompactDb -> viewModelScope.launch {
                compactDatabase()
                _effects.send(ArchiveEffect.Message("Database compacted"))
            }
        }
    }

    fun exportCsv(out: OutputStream, habitId: String?) {
        viewModelScope.launch {
            runCatching {
                out.use { stream ->
                    export(
                        format = ExportFormat.CSV,
                        out = stream,
                        habitIds = habitId?.let(::setOf),
                    )
                }
            }.onSuccess {
                _effects.send(ArchiveEffect.Message("CSV exported"))
            }.onFailure {
                _effects.send(ArchiveEffect.Message("Export failed"))
            }
        }
    }
}
