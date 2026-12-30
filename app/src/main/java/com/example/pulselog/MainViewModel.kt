package com.example.pulselog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.domain.usecase.UpdateProfile
import com.example.pulselog.core.model.perferences.Avatar
import com.example.pulselog.core.model.perferences.ThemeMode
import com.example.pulselog.core.model.perferences.UserProfile
import com.example.pulselog.core.model.perferences.profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(
        val theme: ThemeMode,
        val profile: UserProfile,
    ) : MainUiState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    pref: PreferencesRepository,
    private val updateProfile: UpdateProfile,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = pref.preferences
        .map { MainUiState.Ready(theme = it.theme, profile = it.profile()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    fun saveProfile(name: String, avatar: Avatar) {
        viewModelScope.launch {
            updateProfile(name = name, avatar = avatar)
        }
    }
}
