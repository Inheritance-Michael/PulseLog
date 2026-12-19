package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.perferences.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun update(transform: (UserPreferences) -> UserPreferences)
    suspend fun reset()
}