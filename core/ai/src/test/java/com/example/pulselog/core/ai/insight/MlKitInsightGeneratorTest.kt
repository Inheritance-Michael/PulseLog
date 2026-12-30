package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.testing.FIXED_CLOCK
import com.example.pulselog.core.ai.testing.FakeGenAiEngine
import com.example.pulselog.core.ai.testing.SAMPLE_INPUT
import com.example.pulselog.core.ai.testing.WEEK
import com.example.pulselog.core.model.insight.InsightSource
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class MlKitInsightGeneratorTest {

    private val dispatcher = StandardTestDispatcher()

    @Test
    fun `parses model reply into an on-device insight`() = runTest(dispatcher) {
        val engine = FakeGenAiEngine()

        val insight = MlKitInsightGenerator(engine, FIXED_CLOCK, dispatcher).generate(SAMPLE_INPUT)

        assertEquals(InsightSource.ON_DEVICE_AI, insight.source)
        assertEquals("You kept Morning run going strongly while reading slipped.", insight.summaryText)
        assertEquals(2, insight.keyTrends.size)
        assertEquals(2, insight.actionItems.size)
        assertEquals(WEEK.from, insight.periodStart)
        assertEquals(WEEK.to, insight.periodEnd)
        assertEquals(FIXED_CLOCK.instant(), insight.generatedAt)
    }

    @Test
    fun `sends the system instruction and the prompt built from the input`() = runTest(dispatcher) {
        val engine = FakeGenAiEngine()

        MlKitInsightGenerator(engine, FIXED_CLOCK, dispatcher).generate(SAMPLE_INPUT)

        assertEquals(WeeklyReflectionPrompt.SYSTEM_INSTRUCTION, engine.lastSystemInstruction)
        assertEquals(WeeklyReflectionPrompt.build(InsightFacts(SAMPLE_INPUT)), engine.lastPrompt)
    }

    @Test
    fun `unusable reply throws so the caller can fall back`() = runTest(dispatcher) {
        val engine = FakeGenAiEngine(reply = "Nice week!")

        try {
            MlKitInsightGenerator(engine, FIXED_CLOCK, dispatcher).generate(SAMPLE_INPUT)
            fail("Expected UnusableModelOutputException")
        } catch (e: UnusableModelOutputException) {
            assertTrue(e.message!!.contains("could not be parsed"))
        }
    }
}
