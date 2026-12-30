package com.example.pulselog.core.ai.testing

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.ai.engine.ModelDownloadState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Deterministic stand-in for Gemini Nano (PRD: FakeGenAiEngine). */
class FakeGenAiEngine(
    var status: AiModelStatus = AiModelStatus.AVAILABLE,
    var reply: String = VALID_REPLY,
    var statusError: Exception? = null,
    var generateError: Throwable? = null,
    var generateDelayMs: Long = 0
) : GenAiEngine {
    var statusCalls = 0
        private set
    var generateCalls = 0
        private set
    var lastSystemInstruction: String? = null
        private set
    var lastPrompt: String? = null
        private set

    override suspend fun checkStatus(): AiModelStatus {
        statusCalls++
        statusError?.let { throw it }
        return status
    }

    override fun downloadModel(): Flow<ModelDownloadState> = emptyFlow()

    override suspend fun generate(systemInstruction: String, prompt: String): String {
        generateCalls++
        lastSystemInstruction = systemInstruction
        lastPrompt = prompt
        if (generateDelayMs > 0) delay(generateDelayMs)
        generateError?.let { throw it }
        return reply
    }
}
