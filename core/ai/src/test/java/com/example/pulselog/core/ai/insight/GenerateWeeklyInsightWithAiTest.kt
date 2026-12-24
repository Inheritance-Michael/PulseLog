package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.testing.FIXED_CLOCK
import com.example.pulselog.core.ai.testing.FakeGenAiEngine
import com.example.pulselog.core.ai.testing.FakeHabitRepository
import com.example.pulselog.core.ai.testing.FakeInsightsRepository
import com.example.pulselog.core.ai.testing.FakeJournalRepository
import com.example.pulselog.core.ai.testing.FakePreferencesRepository
import com.example.pulselog.core.ai.testing.TODAY
import com.example.pulselog.core.ai.testing.entry
import com.example.pulselog.core.ai.testing.habit
import com.example.pulselog.core.domain.usecase.GenerateWeeklyInsight
import com.example.pulselog.core.domain.usecase.util.GenerateInsightResult
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.journal.MoodScore
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reviewer's "done" check on the JVM: the real GenerateWeeklyInsight use case, wired like Hilt
 * wires it, returns a valid insight with AICore (AI) and without it (fallback).
 */
class GenerateWeeklyInsightWithAiTest {

    private val dispatcher = StandardTestDispatcher()

    private val habits = FakeHabitRepository(listOf(habit("run", "Morning run"), habit("read", "Read 20 pages")))
    private val journal = FakeJournalRepository(listOf(entry(3, MoodScore.LOW), entry(1, MoodScore.HIGH)))
    private val insights = FakeInsightsRepository(
        completedDays = (0L..4L).map { TODAY.minusDays(it) }.toSet(),
        completedCounts = mapOf("run" to 5, "read" to 2)
    )
    private val preferences = FakePreferencesRepository()

    private fun useCase(engine: FakeGenAiEngine) = GenerateWeeklyInsight(
        habits = habits,
        journal = journal,
        insights = insights,
        generator = AdaptiveInsightGenerator(
            preferences = preferences,
            engine = engine,
            aiGenerator = MlKitInsightGenerator(engine, FIXED_CLOCK, dispatcher),
            fallbackGenerator = FallbackInsightGenerator(FIXED_CLOCK)
        ),
        clock = FIXED_CLOCK
    )

    @Test
    fun `device with AICore gets an on-device AI insight`() = runTest(dispatcher) {
        val engine = FakeGenAiEngine(status = AiModelStatus.AVAILABLE)

        val result = useCase(engine).invoke()

        val insight = (result as GenerateInsightResult.Generated).insight
        assertEquals(InsightSource.ON_DEVICE_AI, insight.source)
        assertEquals(listOf(insight), insights.saved)
        assertTrue(engine.lastPrompt!!.contains("- Morning run (health): 5 of 7 days"))
    }

    @Test
    fun `device without AICore gets a valid fallback insight`() = runTest(dispatcher) {
        val engine = FakeGenAiEngine(status = AiModelStatus.UNAVAILABLE)

        val result = useCase(engine).invoke()

        val insight = (result as GenerateInsightResult.Generated).insight
        assertEquals(InsightSource.FALLBACK, insight.source)
        assertTrue(insight.summaryText.isNotBlank())
        assertTrue(insight.keyTrends.size in 2..3)
        assertTrue(insight.actionItems.size in 2..3)
        assertEquals(TODAY.minusDays(6), insight.periodStart)
        assertEquals(TODAY, insight.periodEnd)
        assertEquals(listOf(insight), insights.saved)
    }
}
