package com.example.pulselog.core.database.repository

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import com.example.pulselog.core.database.PulseLogDatabase
import com.example.pulselog.core.database.PulseLogDatabase.Companion.DB_NAME
import com.example.pulselog.core.database.PulseLogDatabase.Companion.DB_VERSION
import com.example.pulselog.core.database.dao.HabitDao
import com.example.pulselog.core.database.dao.InsightsDao
import com.example.pulselog.core.database.dao.JournalDao
import com.example.pulselog.core.domain.repository.BackupRepository
import com.example.pulselog.core.model.backup.RejectReason
import com.example.pulselog.core.model.backup.RestoreResult
import com.example.pulselog.core.model.backup.StorageStats
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.time.Clock
import javax.inject.Inject

class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: PulseLogDatabase,
    private val insightsDao: InsightsDao,
    private val journalDao: JournalDao,
    private val habitDao: HabitDao,
    private val clock: Clock,
) : BackupRepository {

    private val dbFile get() = context.getDatabasePath(DB_NAME)
    private val sidecars = listOf("", "-wal", "-shm")

    override fun observeStorageStats() =
        combine(insightsDao.observeTotalCompleted(), journalDao.observeCount()) { checkIns, entries ->
            val size = sidecars.sumOf { File(dbFile.path + it).let { f -> if (f.exists()) f.length() else 0L } }
            StorageStats(size, checkIns, entries)
        }.flowOn(Dispatchers.IO)

    override suspend fun writeSnapshot(out: OutputStream) = withContext(Dispatchers.IO) {
        // Fold the WAL into the main file so one .sqlite file is the complete database
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
        dbFile.inputStream().use { it.copyTo(out) }
        out.flush()
    }

    override suspend fun restoreSnapshot(input: InputStream): RestoreResult = withContext(Dispatchers.IO) {
        val temp = File(context.cacheDir, "restore.sqlite")
        try {
            temp.outputStream().use { input.copyTo(it) }
            verify(temp)?.let { return@withContext RestoreResult.Rejected(it) } // live DB untouched on failure
            db.close()
            sidecars.forEach { File(dbFile.path + it).delete() }
            temp.copyTo(dbFile, overwrite = true)
            RestoreResult.RestartRequired
        } finally {
            temp.delete()
        }
    }

    private fun verify(file: File): RejectReason? = try {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { s ->
            when {
                !s.integrityOk() -> RejectReason.CORRUPT
                s.version > DB_VERSION -> RejectReason.NEWER_THAN_APP
                REQUIRED_TABLES.any { !s.hasTable(it) } -> RejectReason.MISSING_TABLES
                else -> null
            }
        }
    } catch (e: SQLiteException) {
        RejectReason.NOT_A_DATABASE
    }

    override suspend fun compact() = withContext(Dispatchers.IO) {
        habitDao.purgeDeleted(clock.millis() - 30L * 24 * 60 * 60 * 1000) // logs cascade-delete
        db.openHelper.writableDatabase.execSQL("VACUUM")                    // reclaim the freed space
    }

    override suspend fun wipeAll() =
        withContext(Dispatchers.IO) { db.clearAllTables() }

    private companion object {
        val REQUIRED_TABLES = listOf("habits", "habit_logs", "journal_entries", "journal_tags")
    }
}

private fun SQLiteDatabase.integrityOk() =
    rawQuery("PRAGMA integrity_check", null).use { it.moveToFirst() && it.getString(0) == "ok" }

private fun SQLiteDatabase.hasTable(name: String) =
    rawQuery("SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?", arrayOf(name))
        .use { it.moveToFirst() }