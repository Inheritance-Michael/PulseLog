package com.example.pulselog.core.domain.repository

enum class OnDeviceAiStatus {
    AVAILABLE,
    DOWNLOADABLE,
    DOWNLOADING,
    UNAVAILABLE,
}

interface AiAvailability {
    suspend fun status(): OnDeviceAiStatus
    suspend fun isOnDeviceAiAvailable(): Boolean = status() == OnDeviceAiStatus.AVAILABLE
}
