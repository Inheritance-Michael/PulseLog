package com.example.pulselog.core.ai.engine

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.SystemInstruction
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [GenAiEngine] backed by the ML Kit GenAI Prompt API (Gemini Nano running in AICore).
 *
 * The client is created lazily, so constructing this class is cheap and safe on any device.
 * Call [close] when the owner (e.g. an app-scoped singleton) is torn down.
 */
class MlKitGenAiEngine(
    modelProvider: () -> GenerativeModel = { Generation.getClient() }
) : GenAiEngine, AutoCloseable {

    private val model: GenerativeModel by lazy(modelProvider)

    override suspend fun checkStatus(): AiModelStatus = when (model.checkStatus()) {
        FeatureStatus.AVAILABLE -> AiModelStatus.AVAILABLE
        FeatureStatus.DOWNLOADABLE -> AiModelStatus.DOWNLOADABLE
        FeatureStatus.DOWNLOADING -> AiModelStatus.DOWNLOADING
        else -> AiModelStatus.UNAVAILABLE
    }

    override fun downloadModel(): Flow<ModelDownloadState> = model.download().map { status ->
        when (status) {
            is DownloadStatus.DownloadStarted -> ModelDownloadState.Started(status.bytesToDownload)
            is DownloadStatus.DownloadProgress -> ModelDownloadState.InProgress(status.totalBytesDownloaded)
            is DownloadStatus.DownloadCompleted -> ModelDownloadState.Completed
            is DownloadStatus.DownloadFailed -> ModelDownloadState.Failed(status.e)
            else -> ModelDownloadState.Failed(IllegalStateException("Unknown download status: $status"))
        }
    }

    override suspend fun generate(systemInstruction: String, prompt: String): String {
        // Older AICore builds don't support a separate system prompt; fold it into the user prompt instead.
        val request = if (model.isSystemPromptAvailable()) {
            generateContentRequest(SystemInstruction(systemInstruction), TextPart(prompt)) { configure() }
        } else {
            generateContentRequest(TextPart("$systemInstruction\n\n$prompt")) { configure() }
        }
        return model.generateContent(request).candidates.firstOrNull()?.text.orEmpty()
    }

    private fun com.google.mlkit.genai.prompt.GenerateContentRequest.Builder.configure() {
        temperature = TEMPERATURE
        topK = TOP_K
        maxOutputTokens = MAX_OUTPUT_TOKENS
    }

    override fun close() {
        model.close()
    }

    private companion object {
        // Low temperature keeps reflections grounded in the user's data rather than creative.
        const val TEMPERATURE = 0.4f
        const val TOP_K = 16
        const val MAX_OUTPUT_TOKENS = 256
    }
}
