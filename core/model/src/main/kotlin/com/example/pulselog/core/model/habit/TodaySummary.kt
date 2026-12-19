package com.example.pulselog.core.model.habit

data class TodaySummary(
    val done: Int,
    val total: Int
) {
    val percent: Int get() = if (total == 0) 0 else done * 100 / total
}

