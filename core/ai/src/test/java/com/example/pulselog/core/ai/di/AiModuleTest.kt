package com.example.pulselog.core.ai.di

import com.example.pulselog.core.ai.insight.AdaptiveInsightGenerator
import com.example.pulselog.core.ai.testing.FIXED_CLOCK
import com.example.pulselog.core.ai.testing.FakeGenAiEngine
import com.example.pulselog.core.ai.testing.SAMPLE_INPUT
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.perferences.UserPreferences
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiModuleTest {

    private val preferences = object : PreferencesRepository {
        override val preferences = flowOf(UserPreferences(aiReflectionsEnabled = true))
        override suspend fun update(transform: (UserPreferences) -> UserPreferences) = Unit
        override suspend fun reset() = Unit
    }

    // Real time on purpose: the production wiring runs inference on Dispatchers.Default, and
    // runTest's virtual clock would skip straight past the 20 s timeout while it waits.
    @Test
    fun `binds the adaptive generator on the provided engine`() = runBlocking {
        val engine = FakeGenAiEngine()

        val generator = AiModule.provideInsightGenerator(preferences, engine, FIXED_CLOCK)
        val insight = generator.generate(SAMPLE_INPUT)

        assertTrue(generator is AdaptiveInsightGenerator)
        assertEquals(1, engine.generateCalls)
        assertEquals(InsightSource.ON_DEVICE_AI, insight.source)
    }
}
