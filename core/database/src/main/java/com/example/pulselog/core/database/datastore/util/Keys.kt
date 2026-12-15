package com.example.pulselog.core.database.datastore.util

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object Keys {
    val THEME = stringPreferencesKey("theme")
    val HAPTICS = stringPreferencesKey("haptics")
    val FIRST_DAY = intPreferencesKey("first_day_of_week")   // ISO 1..7
    val AI = booleanPreferencesKey("ai_reflections_enabled")
    val SNAP_ON = booleanPreferencesKey("auto_snapshot_enabled")
    val SNAP_MIN = intPreferencesKey("auto_snapshot_minute")
    val BACKUP_URI = stringPreferencesKey("backup_folder_uri")
    val LAST_SNAP = longPreferencesKey("last_snapshot_at")
    val DISPLAY_NAME = stringPreferencesKey("display_name")
    val AVATAR = stringPreferencesKey("avatar")
}