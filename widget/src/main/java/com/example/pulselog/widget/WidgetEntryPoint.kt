package com.example.pulselog.widget

import com.example.pulselog.core.domain.usecase.GetWidgetState
import com.example.pulselog.core.domain.usecase.ToggleHabit
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun getWidgetState(): GetWidgetState
    fun toggleHabit(): ToggleHabit
}
