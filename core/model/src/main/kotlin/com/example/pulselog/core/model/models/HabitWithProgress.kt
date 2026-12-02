package com.example.pulselog.core.model.models

data class HabitWithProgress(
    val habit: Habit,
    val progress: Int,
    val isCompleted: Boolean,
    val streak: Streak,
)
