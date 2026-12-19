package com.example.pulselog.core.database.datastore.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.example.pulselog.core.database.datastore.toUserPreferences
import com.example.pulselog.core.database.datastore.write
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.perferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

import javax.inject.Inject

class PreferencesRepositoryImpl @Inject constructor(
    private val store: DataStore<Preferences>,
) : PreferencesRepository {

    override val preferences: Flow<UserPreferences> = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toUserPreferences() }

    override suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        store.edit { it.write(transform(it.toUserPreferences())) }
    }

    override suspend fun reset() { store.edit { it.clear() } }
}