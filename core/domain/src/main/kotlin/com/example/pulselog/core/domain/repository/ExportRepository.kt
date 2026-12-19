package com.example.pulselog.core.domain.repository

import com.example.pulselog.core.model.backup.ExportData

interface ExportRepository {
    suspend fun loadAll(): ExportData
}