package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.testing.FIXED_CLOCK
import com.example.pulselog.core.ai.testing.FakeGenAiEngine
import com.example.pulselog.core.ai.testing.FakePreferencesRepository
import com.example.pulselog.core.ai.testing.SAMPLE_INPUT
import com.example.pulselog.core.ai.testing.input
import com.example.pulselog.core.model.insight.InsightSource
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdaptiveInsightGeneratorTest {

    private val dispatcher = StandardTestDispatcher()
    private val engine = FakeGenAiEngine()
    private val preferences = FakePreferencesRepository()

    private val generator = AdaptiveInsightGenerator(
        preferences = preferences,
        engine = engine,
        aiGenerator = MlKitInsightGenerator(engine, FIXED_CLOCK, dispatcher),
        fallbackGenerator = FallbackInsightGenerator(FIXED_CLOCK),
        timeout = 20.seconds
    )

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    private suspend fun source() = generator.generate(SAMPLE_INPUT).source

    @Test
    fun `setting on and model available uses on-device AI`() = test {
        assertEquals(InsightSource.ON_DEVICE_AI, source())
        assertEquals(1, engine.generateCalls)
    }

    @Test
    fun `setting off falls back without touching the model`() = test {
        preferences.aiEnabled = false

        assertEquals(InsightSource.FALLBACK, source())
        assertEquals(0, engine.statusCalls)
        assertEquals(0, engine.generateCalls)
    }

    @Test
    fun `every non-available model status falls back without inference`() = test {
        listOf(AiModelStatus.UNAVAILABLE, AiModelStatus.DOWNLOADABLE, AiModelStatus.DOWNLOADING).forEach {
            engine.status = it

            assertEquals("status $it", InsightSource.FALLBACK, source())
        }
        assertEquals(0, engine.generateCalls)
    }

    @Test
    fun `status check error falls back`() = test {
        engine.statusError = IllegalStateException("AICore missing")

        assertEquals(InsightSource.FALLBACK, source())
    }

    @Test
    fun `inference error falls back`() = test {
        engine.generateError = RuntimeException("inference failed")

        assertEquals(InsightSource.FALLBACK, source())
    }

    @Test
    fun `empty or unusable output falls back`() = test {
        listOf("", "   ", "Nice week!").forEach {
            engine.reply = it

            assertEquals("reply '$it'", InsightSource.FALLBACK, source())
        }
    }

    @Test
    fun `slow model times out and falls back`() = test {
        engine.generateDelayMs = 60_000

        assertEquals(InsightSource.FALLBACK, source())
        assertEquals(20_000, currentTime)
    }

    @Test
    fun `preferences error falls back`() = test {
        preferences.error = IllegalStateException("DataStore corrupted")

        assertEquals(InsightSource.FALLBACK, source())
    }

    @Test
    fun `nothing to reflect on skips the model`() = test {
        assertEquals(InsightSource.FALLBACK, generator.generate(input()).source)
        assertEquals(0, engine.statusCalls)
    }

    @Test(expected = CancellationException::class)
    fun `cancellation is propagated, not swallowed by the fallback`() = test {
        engine.generateError = CancellationException("screen closed")

        generator.generate(SAMPLE_INPUT)
    }
}
