package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.perferences.UserPreferences
import javax.inject.Inject

class UpdatePreferences @Inject constructor(
    private val prefs: PreferencesRepository,
) {
    suspend operator fun invoke(transform: (UserPreferences) -> UserPreferences) = prefs.update(transform)
}
