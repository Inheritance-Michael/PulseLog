package com.example.pulselog.feature.dashboard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.usecase.AdoptBlueprint
import com.example.pulselog.core.domain.usecase.ObserveDashboardHeader
import com.example.pulselog.core.domain.usecase.ObserveLatestInsight
import com.example.pulselog.core.domain.usecase.ObservePreferences
import com.example.pulselog.core.domain.usecase.ObserveToday
import com.example.pulselog.core.domain.usecase.ObserveWeekStrip
import com.example.pulselog.core.domain.usecase.ReorderHabits
import com.example.pulselog.core.domain.usecase.SetHabitProgress
import com.example.pulselog.core.domain.usecase.ToggleHabit
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.feature.dashboard.event.DashboardEvent
import com.example.pulselog.feature.dashboard.state.DashboardUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeToday: ObserveToday,
    observeWeekStrip: ObserveWeekStrip,
    observeHeader: ObserveDashboardHeader,
    observeLatestInsight: ObserveLatestInsight,
    observePreferences: ObservePreferences,
    private val toggleHabit: ToggleHabit,
    private val setHabitProgress: SetHabitProgress,
    private val adoptBlueprint: AdoptBlueprint,
    private val reorderHabits: ReorderHabits,
    private val clock: Clock,
) : ViewModel() {
    private val selectedDate = MutableStateFlow<LocalDate?>(null)
    private val selectedCategory = MutableStateFlow<HabitCategory?>(null)

    private val todayFlow: Flow<LocalDate> = flow {
        while (true) {
            val now = ZonedDateTime.now(clock)
            emit(now.toLocalDate())
            val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            delay(Duration.between(now, nextMidnight).toMillis().milliseconds)
        }
    }.distinctUntilChanged()

    private val hapticsFlow = observePreferences().map { it.haptics }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DashboardUiState> =
        combine(todayFlow, selectedDate, selectedCategory) { today, selected, category ->
            Triple(today, selected ?: today, category)
        }.flatMapLatest { (today, date, category) ->
            combine(
                observeToday(date),
                observeWeekStrip(date),
                observeHeader(),
                observeLatestInsight(),
                hapticsFlow,
            ) { overview, week, header, insight, haptics ->
                val state: DashboardUiState = DashboardUiState.Success(
                    today = today,
                    selectedDate = date,
                    weekStrip = week,
                    header = header,
                    summary = overview.summary,
                    habits = overview.items.filter { category == null || it.habit.category == category },
                    categories = overview.items.map { it.habit.category }.distinct(),
                    selectedCategory = category,
                    latestInsight = insight,
                    hasAnyHabits = overview.hasAnyHabits,
                    haptics = haptics,
                )
                state
            }
        }.catch { emit(DashboardUiState.Error) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)

    fun onEvent(event: DashboardEvent) {
        when (event) {
            is DashboardEvent.SelectDate ->
                selectedDate.value = event.date.takeUnless { it == LocalDate.now(clock) }
            is DashboardEvent.SelectCategory -> selectedCategory.value = event.category
            is DashboardEvent.ToggleHabit -> viewModelScope.launch {
                toggleHabit(event.habitId, selectedDate.value ?: LocalDate.now(clock))
            }
            is DashboardEvent.SetProgress -> viewModelScope.launch {
                setHabitProgress(event.habitId, selectedDate.value ?: LocalDate.now(clock), event.progress)
            }
            is DashboardEvent.AdoptBlueprint -> viewModelScope.launch {
                adoptBlueprint(event.blueprint)
            }
            is DashboardEvent.ReorderHabits -> viewModelScope.launch {
                reorderHabits(event.orderedIds)
            }
        }
    }
}
