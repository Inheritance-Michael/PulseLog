package com.example.pulselog.core.database.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import com.example.pulselog.core.database.datastore.util.Keys
import com.example.pulselog.core.model.perferences.UserPreferences
import java.time.DayOfWeek
import java.time.Instant

private inline fun <reified E : Enum<E>> String?.toEnum(default: E): E =
    enumValues<E>().firstOrNull { it.name == this } ?: default

// DataStore's raw bag -> your typed data class
internal fun Preferences.toUserPreferences(): UserPreferences {
    val d = UserPreferences() // defaults live in the model only
    return UserPreferences(
        theme = this[Keys.THEME].toEnum(d.theme),
        haptics = this[Keys.HAPTICS].toEnum(d.haptics),
        firstDayOfWeek = this[Keys.FIRST_DAY]?.let { DayOfWeek.of(it.coerceIn(1, 7)) } ?: d.firstDayOfWeek,
        aiReflectionsEnabled = this[Keys.AI] ?: d.aiReflectionsEnabled,
        autoSnapshotEnabled = this[Keys.SNAP_ON] ?: d.autoSnapshotEnabled,
        autoSnapshotMinuteOfDay = this[Keys.SNAP_MIN] ?: d.autoSnapshotMinuteOfDay,
        backupFolderUri = this[Keys.BACKUP_URI],
        lastSnapshotAt = this[Keys.LAST_SNAP]?.let(Instant::ofEpochMilli),
        displayName = this[Keys.DISPLAY_NAME] ?: d.displayName,
        avatar = this[Keys.AVATAR].toEnum(d.avatar),
    )
}

// Your typed data class -> DataStore's raw bag
internal fun MutablePreferences.write(p: UserPreferences) {
    this[Keys.THEME] = p.theme.name
    this[Keys.HAPTICS] = p.haptics.name
    this[Keys.FIRST_DAY] = p.firstDayOfWeek.value
    this[Keys.AI] = p.aiReflectionsEnabled
    this[Keys.SNAP_ON] = p.autoSnapshotEnabled
    this[Keys.SNAP_MIN] = p.autoSnapshotMinuteOfDay

    // Local vals: Kotlin can't smart-cast a public property from another module
    val uri = p.backupFolderUri
    if (uri != null) this[Keys.BACKUP_URI] = uri else remove(Keys.BACKUP_URI)

    val last = p.lastSnapshotAt
    if (last != null) this[Keys.LAST_SNAP] = last.toEpochMilli() else remove(Keys.LAST_SNAP)

    this[Keys.DISPLAY_NAME] = p.displayName
    this[Keys.AVATAR] = p.avatar.name
}