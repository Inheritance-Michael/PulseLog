package com.example.pulselog.core.domain.repository

interface SnapshotScheduler {
    fun apply(enabled: Boolean, minuteOfDay: Int)
}