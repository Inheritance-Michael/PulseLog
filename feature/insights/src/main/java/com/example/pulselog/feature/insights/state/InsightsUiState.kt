package com.example.pulselog.feature.insights.state

import com.example.pulselog.core.domain.repository.OnDeviceAiStatus
import com.example.pulselog.core.model.insight.InsightRange
import com.example.pulselog.core.model.insight.InsightsOverview
import com.example.pulselog.core.model.insight.WeeklyInsight

sealed interface GenerationState {
    data object Idle : GenerationState
    data object Generating : GenerationState
    data class NotEnoughData(val daysLogged: Int, val required: Int) : GenerationState
    data object Failed : GenerationState
}

sealed interface InsightsUiState {
    data object Loading : InsightsUiState
    data object Error : InsightsUiState
    data class Success(
        val selectedRange: InsightRange = InsightRange.LAST_7_DAYS,
        val overview: InsightsOverview,
        val latestInsight: WeeklyInsight? = null,
        val generation: GenerationState = GenerationState.Idle,
        val aiStatus: OnDeviceAiStatus = OnDeviceAiStatus.UNAVAILABLE,
    ) : InsightsUiState
}

sealed interface InsightsEvent {
    data class SelectRange(val range: InsightRange) : InsightsEvent
    data object Regenerate : InsightsEvent
}
