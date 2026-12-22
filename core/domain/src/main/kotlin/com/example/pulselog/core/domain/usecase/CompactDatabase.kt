package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.BackupRepository
import javax.inject.Inject

class CompactDatabase @Inject constructor(
    private val backup: BackupRepository,
) {
    suspend operator fun invoke() = backup.compact()
}
