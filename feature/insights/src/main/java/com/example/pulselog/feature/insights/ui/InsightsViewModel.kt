package com.example.pulselog.feature.insights.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.repository.AiAvailability
import com.example.pulselog.core.domain.repository.OnDeviceAiStatus
import com.example.pulselog.core.domain.usecase.GenerateWeeklyInsight
import com.example.pulselog.core.domain.usecase.ObserveInsight
import com.example.pulselog.core.domain.usecase.ObserveLatestInsight
import com.example.pulselog.core.domain.usecase.util.GenerateInsightResult
import com.example.pulselog.core.model.insight.InsightRange
import com.example.pulselog.feature.insights.state.GenerationState
import com.example.pulselog.feature.insights.state.InsightsEvent
import com.example.pulselog.feature.insights.state.InsightsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val observeInsight: ObserveInsight,
    observeLatestInsight: ObserveLatestInsight,
    private val generateWeeklyInsight: GenerateWeeklyInsight,
    private val aiAvailability: AiAvailability,
) : ViewModel() {

    private val selectedRange = MutableStateFlow(InsightRange.LAST_7_DAYS)
    private val generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    private val aiStatus = MutableStateFlow(OnDeviceAiStatus.UNAVAILABLE)

    init {
        viewModelScope.launch {
            aiStatus.value = runCatching { aiAvailability.status() }
                .getOrDefault(OnDeviceAiStatus.UNAVAILABLE)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val overviewFlow = selectedRange.flatMapLatest { range -> observeInsight(range) }

    val uiState: StateFlow<InsightsUiState> = combine(
        selectedRange,
        overviewFlow,
        observeLatestInsight(),
        generationState,
        aiStatus,
    ) { range, overview, latest, gen, status ->
        InsightsUiState.Success(
            selectedRange = range,
            overview = overview,
            latestInsight = latest,
            generation = gen,
            aiStatus = status,
        ) as InsightsUiState
    }.catch { emit(InsightsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState.Loading)

    fun onEvent(event: InsightsEvent) {
        when (event) {
            is InsightsEvent.SelectRange -> selectedRange.value = event.range
            InsightsEvent.Regenerate -> regenerate()
        }
    }

    private fun regenerate() {
        if (generationState.value is GenerationState.Generating) return
        generationState.value = GenerationState.Generating
        viewModelScope.launch {
            runCatching { generateWeeklyInsight() }
                .onSuccess { result ->
                    generationState.value = when (result) {
                        is GenerateInsightResult.Generated -> GenerationState.Idle
                        is GenerateInsightResult.NotEnoughData ->
                            GenerationState.NotEnoughData(result.daysLogged, result.required)
                    }
                }
                .onFailure { generationState.value = GenerationState.Failed }
        }
    }
}
