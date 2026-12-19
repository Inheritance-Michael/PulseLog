package com.example.pulselog.core.database.service

object Sql {
    const val ACTIVE_HABIT = "h.archived_at IS NULL AND h.deleted_at IS NULL"
}