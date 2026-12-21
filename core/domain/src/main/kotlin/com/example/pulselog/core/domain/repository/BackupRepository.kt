package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.backup.RestoreResult
import com.example.pulselog.core.model.backup.StorageStats
import kotlinx.coroutines.flow.Flow
import java.io.InputStream
import java.io.OutputStream

interface BackupRepository {
    fun observeStorageStats(): Flow<StorageStats>
    suspend fun writeSnapshot(out: OutputStream)
    suspend fun restoreSnapshot(input: InputStream): RestoreResult
    suspend fun compact()
    suspend fun wipeAll()
}