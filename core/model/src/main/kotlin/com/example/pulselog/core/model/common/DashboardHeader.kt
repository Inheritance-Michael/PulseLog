package com.example.pulselog.core.model.common

import com.example.pulselog.core.model.habit.Streak

data class DashboardHeader(
    val completedToday: Boolean,
    val calibration: CalibrationStatus,
    val streak: Streak
)
