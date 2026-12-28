package com.example.pulselog.core.ai.engine

import kotlinx.coroutines.flow.Flow

/**
 * Thin abstraction over an on-device generative model (Gemini Nano via AICore).
 *
 * Keeping the ML Kit client behind this interface lets [com.example.pulselog.core.ai.MlKitInsightGenerator]
 * be unit-tested on the JVM with a fake engine, without AICore hardware.
 */
interface GenAiEngine {

    /** Reports whether the on-device model can run right now. */
    suspend fun checkStatus(): AiModelStatus

    /**
     * Asks AICore to download the model. Only meaningful when [checkStatus] returns
     * [AiModelStatus.DOWNLOADABLE]. AICore performs the download, so the app itself
     * still needs no INTERNET permission.
     */
    fun downloadModel(): Flow<ModelDownloadState>

    /**
     * Runs a single inference and returns the raw model text.
     * Throws if the model is unavailable or inference fails.
     */
    suspend fun generate(systemInstruction: String, prompt: String): String
}

/** Runtime availability of the on-device model, mirroring ML Kit's FeatureStatus. */
enum class AiModelStatus {
    AVAILABLE,
    DOWNLOADABLE,
    DOWNLOADING,
    UNAVAILABLE
}

/** Progress of a model download triggered through [GenAiEngine.downloadModel]. */
sealed interface ModelDownloadState {
    data class Started(val bytesToDownload: Long) : ModelDownloadState
    data class InProgress(val bytesDownloaded: Long) : ModelDownloadState
    data object Completed : ModelDownloadState
    data class Failed(val cause: Throwable) : ModelDownloadState
}
