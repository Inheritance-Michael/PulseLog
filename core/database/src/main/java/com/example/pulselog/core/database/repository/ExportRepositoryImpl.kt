package com.example.pulselog.core.database.repository

import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.HabitLogDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.database.mapper.toDomain
import com.example.pulselog.core.domain.repository.ExportRepository
import com.example.pulselog.core.model.backup.ExportData
import javax.inject.Inject
import java.time.Clock

class ExportRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val logDao: HabitLogDao,
    private val journalDao: JournalDao,
    private val clock: Clock,
) : ExportRepository {
    override suspend fun loadAll() = ExportData(
        exportedAt = clock.instant(),
        habits = habitDao.getAllNotDeleted().map { it.toDomain() },
        logs = logDao.getAllForExport().map { it.toDomain() },
        entries = journalDao.getAll().map { it.toDomain() },
    )
}