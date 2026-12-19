package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.WeeklyInsight

interface InsightGenerator {
    suspend fun generate(input: InsightInput): WeeklyInsight
}