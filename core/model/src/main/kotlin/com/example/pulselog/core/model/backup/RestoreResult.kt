package com.example.pulselog.core.model.backup

sealed interface RestoreResult {
    data object RestartRequired: RestoreResult
    data class Rejected(val reason: RejectReason): RestoreResult
}