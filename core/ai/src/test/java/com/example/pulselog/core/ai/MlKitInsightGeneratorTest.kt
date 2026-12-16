package com.example.pulselog.core.ai

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.model.MoodScore
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MlKitInsightGeneratorTest {

    private val dispatcher = StandardTestDispatcher()
    private val habits = listOf(habit("Read", streak = 4, done = true), habit("Run", streak = 1))
    private val entries = listOf(entry(1, MoodScore.GOOD))

    private fun generator(engine: FakeGenAiEngine) =
        MlKitInsightGenerator(engine = engine, clock = FIXED_CLOCK, dispatcher = dispatcher)

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun `available model produces AI insight from parsed reply`() = test {
        val engine = FakeGenAiEngine()

        val insight = generator(engine).generateWeeklyInsight(habits, entries)

        assertTrue(insight.generatedByAi)
        assertEquals("You stayed consistent this week.", insight.summaryText)
        assertEquals("Keep showing up.", insight.motivationalQuote)
        assertEquals("Read", insight.topHabitName)
        assertEquals(TODAY.minusDays(6), insight.startDate)
        assertEquals(TODAY, insight.endDate)
        assertTrue(engine.lastPrompt!!.contains("Read"))
    }

    @Test
    fun `missing quote in reply uses the weekly fallback quote`() = test {
        val engine = FakeGenAiEngine(reply = "You had a good week.")

        val insight = generator(engine).generateWeeklyInsight(habits, entries)

        assertTrue(insight.generatedByAi)
        assertEquals("You had a good week.", insight.summaryText)
        assertEquals(ReflectionQuotes.forWeek(TODAY.minusDays(6)), insight.motivationalQuote)
    }

    @Test
    fun `every non-available status falls back without running inference`() = test {
        listOf(AiModelStatus.UNAVAILABLE, AiModelStatus.DOWNLOADABLE, AiModelStatus.DOWNLOADING).forEach { status ->
            val engine = FakeGenAiEngine(status = status)

            val insight = generator(engine).generateWeeklyInsight(habits, entries)

            assertFalse("$status should fall back", insight.generatedByAi)
            assertEquals(0, engine.generateCalls)
        }
    }

    @Test
    fun `status check error falls back`() = test {
        val engine = FakeGenAiEngine(statusError = IllegalStateException("AICore missing"))

        assertFalse(generator(engine).generateWeeklyInsight(habits, entries).generatedByAi)
    }

    @Test
    fun `inference error falls back`() = test {
        val engine = FakeGenAiEngine(generateError = RuntimeException("inference failed"))

        val insight = generator(engine).generateWeeklyInsight(habits, entries)

        assertFalse(insight.generatedByAi)
        assertEquals(1, engine.generateCalls)
    }

    @Test
    fun `blank reply falls back`() = test {
        val engine = FakeGenAiEngine(reply = "   ")

        assertFalse(generator(engine).generateWeeklyInsight(habits, entries).generatedByAi)
    }

    @Test
    fun `no data skips the model entirely`() = test {
        val engine = FakeGenAiEngine()

        val insight = generator(engine).generateWeeklyInsight(emptyList(), emptyList())

        assertFalse(insight.generatedByAi)
        assertEquals(0, engine.generateCalls)
    }

    @Test(expected = CancellationException::class)
    fun `cancellation is not swallowed by the fallback`() = test {
        val engine = FakeGenAiEngine(generateError = CancellationException("cancelled"))

        generator(engine).generateWeeklyInsight(habits, entries)
    }
}
