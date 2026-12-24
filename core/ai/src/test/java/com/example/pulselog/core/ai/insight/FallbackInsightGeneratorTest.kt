package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.testing.FIXED_CLOCK
import com.example.pulselog.core.ai.testing.SAMPLE_INPUT
import com.example.pulselog.core.ai.testing.WEEK
import com.example.pulselog.core.ai.testing.adherence
import com.example.pulselog.core.ai.testing.entry
import com.example.pulselog.core.ai.testing.input
import com.example.pulselog.core.model.habit.Streak
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.journal.MoodScore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FallbackInsightGeneratorTest {

    private val generator = FallbackInsightGenerator(FIXED_CLOCK)

    private fun assertShape(trends: List<String>, actions: List<String>) {
        assertTrue("2–3 trends, got $trends", trends.size in 2..3)
        assertTrue("2–3 actions, got $actions", actions.size in 2..3)
        assertTrue((trends + actions).none { it.isBlank() })
    }

    @Test
    fun `metadata comes from the input window and clock`() = runTest {
        val insight = generator.generate(SAMPLE_INPUT)

        assertEquals(InsightSource.FALLBACK, insight.source)
        assertEquals(WEEK.from, insight.periodStart)
        assertEquals(WEEK.to, insight.periodEnd)
        assertEquals(FIXED_CLOCK.instant(), insight.generatedAt)
    }

    @Test
    fun `typical week gives summary, trends and actions from the data`() = runTest {
        val insight = generator.generate(SAMPLE_INPUT)

        assertEquals(
            "You completed 57% of your planned check-ins this week (12 of 21). " +
                "You're on a 4-day streak. Your mood averaged neutral.",
            insight.summaryText
        )
        assertEquals(
            listOf(
                "Morning run was your most consistent habit: 6 of 7 days.",
                "Read 20 pages was hardest to keep up: 2 of 7 days.",
                "Your mood lifted over the week, averaging neutral."
            ),
            insight.keyTrends
        )
        assertEquals(
            listOf(
                "Give Read 20 pages a fixed time each day to get it above 2 of 7 days.",
                "Write a short journal entry on at least 3 days next week.",
                "Protect your 4-day streak by logging before the evening."
            ),
            insight.actionItems
        )
    }

    @Test
    fun `falling mood is called out with a supportive action`() = runTest {
        val insight = generator.generate(
            input(
                adherence = listOf(adherence("Run", 7)),
                entries = listOf(
                    entry(6, MoodScore.VERY_HIGH),
                    entry(4, MoodScore.HIGH),
                    entry(2, MoodScore.LOW),
                    entry(0, MoodScore.VERY_LOW)
                ),
                streak = Streak(7, 7)
            )
        )

        assertTrue(insight.keyTrends.any { it.contains("dipped") })
        assertTrue(insight.actionItems.any { it.contains("you enjoy") })
        assertShape(insight.keyTrends, insight.actionItems)
    }

    @Test
    fun `perfect week with no journal still gives 2 to 3 of each`() = runTest {
        val insight = generator.generate(
            input(adherence = listOf(adherence("Run", 7)), streak = Streak(12, 12))
        )

        assertShape(insight.keyTrends, insight.actionItems)
        assertTrue(insight.summaryText.contains("100%"))
        assertTrue(insight.actionItems.contains("Keep your current routine. It's working."))
    }

    @Test
    fun `journal only week with no streak still gives 2 to 3 of each`() = runTest {
        val insight = generator.generate(input(entries = listOf(entry(1, MoodScore.NEUTRAL))))

        assertShape(insight.keyTrends, insight.actionItems)
        assertTrue(insight.actionItems.contains("Log one habit today to start a new streak."))
    }

    @Test
    fun `empty input does not crash and still has the full shape`() = runTest {
        val insight = generator.generate(input())

        assertTrue(insight.summaryText.startsWith("Not enough activity"))
        assertShape(insight.keyTrends, insight.actionItems)
    }

    @Test
    fun `habits with no expected days are ignored`() = runTest {
        val insight = generator.generate(
            input(adherence = listOf(adherence("New habit", 0, expected = 0), adherence("Run", 5)))
        )

        assertTrue(insight.summaryText.contains("(5 of 7)"))
        assertTrue(insight.keyTrends.none { it.contains("New habit") })
    }

    @Test
    fun `same input gives the same text`() = runTest {
        val a = generator.generate(SAMPLE_INPUT)
        val b = generator.generate(SAMPLE_INPUT)

        assertEquals(a, b)
    }
}
