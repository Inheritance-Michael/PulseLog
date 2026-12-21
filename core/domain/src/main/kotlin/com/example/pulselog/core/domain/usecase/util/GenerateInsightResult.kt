package com.example.pulselog.core.domain.usecase.util

import com.example.pulselog.core.model.insight.WeeklyInsight

sealed interface GenerateInsightResult {
    data class Generated(val insight: WeeklyInsight) : GenerateInsightResult
    data class NotEnoughData(val daysLogged: Int, val required: Int) : GenerateInsightResult
}
