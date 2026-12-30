package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.BackupRepository
import com.example.pulselog.core.model.backup.RestoreResult
import java.io.InputStream
import javax.inject.Inject

class RestoreSnapshot @Inject constructor(
    private val backup: BackupRepository,
) {
    suspend operator fun invoke(input: InputStream): RestoreResult = backup.restoreSnapshot(input)
}
