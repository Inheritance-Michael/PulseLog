package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.InsightsRepository
import com.example.pulselog.core.model.insight.WeeklyInsight
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLatestInsight @Inject constructor(
    private val insight: InsightsRepository
){
    operator fun invoke(): Flow<WeeklyInsight?>{
        return insight.observeLatestInsight()
    }
}