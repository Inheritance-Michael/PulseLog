package com.example.pulselog.core.ai

import com.example.pulselog.core.model.MoodScore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FallbackInsightGeneratorTest {

    private val generator = FallbackInsightGenerator(FIXED_CLOCK)

    @Test
    fun `empty data asks the user to start tracking`() = runTest {
        val insight = generator.generateWeeklyInsight(emptyList(), emptyList())

        assertFalse(insight.generatedByAi)
        assertTrue(insight.summaryText.startsWith("Start tracking"))
        assertNull(insight.topHabitName)
    }

    @Test
    fun `summary covers completion, top streak and mood`() = runTest {
        val habits = listOf(habit("Read", streak = 5, done = true), habit("Run", streak = 2), habit("Stretch"))
        val entries = listOf(entry(3, MoodScore.GOOD), entry(1, MoodScore.GOOD))

        val insight = generator.generateWeeklyInsight(habits, entries)

        assertEquals(
            "You've completed 1 of 3 habits today. " +
                "Your strongest streak is 5 days of Read. Keep it going. " +
                "You journaled on 2 of the last 7 days, and your mood averaged good.",
            insight.summaryText
        )
        assertEquals("Read", insight.topHabitName)
    }

    @Test
    fun `no completions and no journal get encouraging prompts`() = runTest {
        val insight = generator.generateWeeklyInsight(listOf(habit("Read")), emptyList())

        assertEquals(
            "Nothing checked off yet today. One small win is enough to start. " +
                "Try a quick journal entry to capture how your week feels.",
            insight.summaryText
        )
    }

    @Test
    fun `rising and falling mood trends are described`() = runTest {
        val rising = generator.generateWeeklyInsight(
            emptyList(),
            listOf(entry(5, MoodScore.LOW), entry(0, MoodScore.GREAT))
        )
        val falling = generator.generateWeeklyInsight(
            emptyList(),
            listOf(entry(5, MoodScore.GREAT), entry(0, MoodScore.VERY_LOW))
        )

        assertTrue(rising.summaryText.contains("lifting"))
        assertTrue(falling.summaryText.contains("dipped"))
    }

    @Test
    fun `entries outside the 7-day window are ignored`() = runTest {
        val insight = generator.generateWeeklyInsight(
            emptyList(),
            listOf(entry(7, MoodScore.VERY_LOW), entry(30, MoodScore.VERY_LOW), entry(6, MoodScore.GREAT))
        )

        assertTrue(insight.summaryText.contains("journaled on 1 of the last 7 days"))
        assertTrue(insight.summaryText.contains("averaged great"))
    }

    @Test
    fun `same week gives the same text`() = runTest {
        val habits = listOf(habit("Read", streak = 3, done = true))
        val a = generator.generateWeeklyInsight(habits, emptyList())
        val b = generator.generateWeeklyInsight(habits, emptyList())

        assertEquals(a.summaryText, b.summaryText)
        assertEquals(a.motivationalQuote, b.motivationalQuote)
    }
}
