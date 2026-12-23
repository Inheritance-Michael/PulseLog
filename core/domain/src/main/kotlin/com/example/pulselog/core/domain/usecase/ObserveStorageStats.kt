package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.BackupRepository
import com.example.pulselog.core.model.backup.StorageStats
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveStorageStats @Inject constructor(
    private val backup: BackupRepository,
) {
    operator fun invoke(): Flow<StorageStats> = backup.observeStorageStats()
}
