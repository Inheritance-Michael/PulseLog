package com.example.pulselog.core.ai

import com.example.pulselog.core.model.MoodScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyReflectionPromptTest {

    @Test
    fun `parses labelled summary and quote`() {
        val parsed = WeeklyReflectionPrompt.parse("SUMMARY: Great week.\nYou read daily.\nQUOTE: \"Keep going.\"")

        assertEquals(ParsedReflection("Great week. You read daily.", "Keep going."), parsed)
    }

    @Test
    fun `strips markdown and is case-insensitive`() {
        val parsed = WeeklyReflectionPrompt.parse("**Summary:** Solid effort.\n**quote:** Onward.")

        assertEquals(ParsedReflection("Solid effort.", "Onward."), parsed)
    }

    @Test
    fun `unlabelled reply becomes the summary`() {
        assertEquals(ParsedReflection("Nice work this week.", null), WeeklyReflectionPrompt.parse("Nice work this week."))
    }

    @Test
    fun `quote only or blank reply is rejected`() {
        assertNull(WeeklyReflectionPrompt.parse(""))
        assertNull(WeeklyReflectionPrompt.parse("QUOTE: Just a quote."))
        assertNull(WeeklyReflectionPrompt.parse("SUMMARY:   \nQUOTE: x"))
    }

    @Test
    fun `prompt includes in-window data only`() {
        val snapshot = WeeklySnapshot.from(
            habits = listOf(habit("Meditate", streak = 3, done = true)),
            entries = listOf(entry(2, MoodScore.GOOD, "Felt calm\nafter yoga"), entry(10, MoodScore.LOW, "Old entry")),
            today = TODAY
        )

        val prompt = WeeklyReflectionPrompt.build(snapshot)

        assertTrue(prompt.contains("Week: 2026-12-10 to 2026-12-16"))
        assertTrue(prompt.contains("Meditate (health): current streak 3 days, best 3 days, done today"))
        assertTrue(prompt.contains("mood good (4/5): \"Felt calm after yoga\""))
        assertFalse(prompt.contains("Old entry"))
    }
}
