package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.perferences.Avatar
import com.example.pulselog.core.model.perferences.ProfileRules
import javax.inject.Inject

class UpdateProfile @Inject constructor(
    private val prefs: PreferencesRepository,
) {
    suspend operator fun invoke(name: String, avatar: Avatar) {
        val normalized = ProfileRules.normalizeName(name)
        prefs.update { it.copy(displayName = normalized, avatar = avatar) }
    }
}
