package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.BackupRepository
import com.example.pulselog.core.domain.repository.PreferencesRepository
import java.io.OutputStream
import java.time.Clock
import javax.inject.Inject

class CreateSnapshot @Inject constructor(
    private val backup: BackupRepository,
    private val prefs: PreferencesRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(out: OutputStream) {
        backup.writeSnapshot(out)
        prefs.update { it.copy(lastSnapshotAt = clock.instant()) } // powers "Today, 8:15 AM"
    }
}