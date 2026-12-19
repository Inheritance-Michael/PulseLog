package com.example.pulselog.core.model.backup

enum class RejectReason{
    NOT_A_DATABASE,
    CORRUPT,
    MISSING_TABLES,
    NEWER_THAN_APP
}

