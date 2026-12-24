package com.example.pulselog.core.ai.insight

import com.example.pulselog.core.ai.testing.SAMPLE_INPUT
import com.example.pulselog.core.ai.testing.VALID_REPLY
import com.example.pulselog.core.ai.testing.entry
import com.example.pulselog.core.ai.testing.input
import com.example.pulselog.core.model.journal.MoodScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyReflectionPromptTest {

    // --- Building ---

    @Test
    fun `prompt contains window, totals, streak, habits and journal`() {
        val prompt = WeeklyReflectionPrompt.build(InsightFacts(SAMPLE_INPUT))

        assertEquals(
            """
            Week: 2026-11-24 to 2026-11-30 (7 days)
            Overall: 12 of 21 planned check-ins completed (57%).
            Streak: current 4 days, longest 9 days.
            Habits:
            - Morning run (health): 6 of 7 days
            - Meditate (health): 4 of 7 days
            - Read 20 pages (health): 2 of 7 days
            Journal entries:
            - 2026-11-25, mood low (2/5): "Skipped my run, felt sluggish."
            - 2026-11-29, mood good (4/5): "Great run!"
            Write the weekly reflection now.
            """.trimIndent(),
            prompt
        )
    }

    @Test
    fun `journal text is flattened to one line`() {
        val prompt = WeeklyReflectionPrompt.build(
            InsightFacts(input(entries = listOf(entry(0, MoodScore.NEUTRAL, "Line one\n\nline   two"))))
        )

        assertTrue(prompt.contains("\"Line one line two\""))
    }

    @Test
    fun `empty sections are stated, not left blank`() {
        val prompt = WeeklyReflectionPrompt.build(InsightFacts(input()))

        assertTrue(prompt.contains("Overall: no habit check-ins were planned."))
        assertTrue(prompt.contains("Habits:\n- none tracked"))
        assertTrue(prompt.contains("Journal entries:\n- none this week"))
    }

    @Test
    fun `system instruction asks for the parsed format`() {
        listOf("SUMMARY:", "TRENDS:", "ACTIONS:").forEach {
            assertTrue(WeeklyReflectionPrompt.SYSTEM_INSTRUCTION.contains(it))
        }
    }

    // --- Parsing ---

    @Test
    fun `parses the requested format`() {
        assertEquals(
            ParsedReflection(
                summary = "You kept Morning run going strongly while reading slipped.",
                trends = listOf("Morning run was done on 6 of 7 days.", "Your mood rose from low to high."),
                actions = listOf("Read 10 pages right after your run.", "Journal on 3 days next week.")
            ),
            WeeklyReflectionPrompt.parse(VALID_REPLY)
        )
    }

    @Test
    fun `tolerates markdown, numbering, header variants and extra items`() {
        val parsed = WeeklyReflectionPrompt.parse(
            """
            **Summary:** Solid week.
            It went well.

            **Key trends:**
            1. One
            2) Two
            • Three
            * Four
            **Action items:** Do this
            - Then that
            """.trimIndent()
        )

        assertEquals(
            ParsedReflection("Solid week. It went well.", listOf("One", "Two", "Three"), listOf("Do this", "Then that")),
            parsed
        )
    }

    @Test
    fun `incomplete or empty replies are rejected`() {
        assertNull(WeeklyReflectionPrompt.parse(""))
        assertNull(WeeklyReflectionPrompt.parse("   \n "))
        assertNull(WeeklyReflectionPrompt.parse("You had a nice week."))
        assertNull(WeeklyReflectionPrompt.parse("SUMMARY: Good.\nTRENDS:\n- One"))
        assertNull(WeeklyReflectionPrompt.parse("SUMMARY: Good.\nACTIONS:\n- One"))
        assertNull(WeeklyReflectionPrompt.parse("SUMMARY:\nTRENDS:\n- One\nACTIONS:\n- Two"))
    }
}
