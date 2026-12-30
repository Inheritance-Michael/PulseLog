package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.perferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePreferences @Inject constructor(
    private val prefs: PreferencesRepository,
) {
    operator fun invoke(): Flow<UserPreferences> = prefs.preferences
}
