package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.habit.Habit

interface ReminderScheduler {
    fun schedule(habit: Habit)
    fun cancel(habitId: String)
}