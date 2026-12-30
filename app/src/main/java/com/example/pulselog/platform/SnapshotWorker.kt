package com.example.pulselog.platform

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class SnapshotWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entry = EntryPointAccessors.fromApplication(applicationContext, PlatformEntryPoint::class.java)
        val prefs = entry.preferencesRepository().preferences.first()
        val treeUriString = prefs.backupFolderUri ?: return Result.success()
        val treeUri = Uri.parse(treeUriString)

        return runCatching {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val fileName = "pulselog_auto_${LocalDate.now()}.sqlite"
            val docUri = DocumentsContract.createDocument(
                applicationContext.contentResolver,
                parentUri,
                "application/octet-stream",
                fileName,
            ) ?: return Result.retry()

            applicationContext.contentResolver.openOutputStream(docUri)?.use { out ->
                entry.createSnapshot()(out)
            } ?: return Result.retry()
            Result.success()
        }.getOrElse { Result.retry() }
    }
}
