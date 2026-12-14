package com.example.pulselog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.perferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    pref: PreferencesRepository,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = pref.preferences
        .map { it.theme }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)
}
