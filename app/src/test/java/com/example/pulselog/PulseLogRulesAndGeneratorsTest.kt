package com.example.pulselog

import com.example.pulselog.core.model.common.AccentTone
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Frequency
import com.example.pulselog.core.model.habit.Goal
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.HabitDraft
import com.example.pulselog.core.model.habit.HabitError
import com.example.pulselog.core.model.habit.HabitGlyph
import com.example.pulselog.core.model.habit.HabitRules
import com.example.pulselog.core.model.habit.ReminderCalculator
import com.example.pulselog.core.model.habit.Streak
import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.JournalRules
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.model.perferences.ProfileRules
import com.example.pulselog.platform.RuleBasedInsightGenerator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZonedDateTime

class PulseLogRulesAndGeneratorsTest {

    private val fixedClock = Clock.fixed(Instant.parse("2026-12-29T08:00:00Z"), ZoneOffset.UTC)

    @Test
    fun profileRulesNormalizesSpacesAndCapsLength() {
        assertEquals("Alex Morgan", ProfileRules.normalizeName("  Alex   Morgan  "))
        assertEquals("", ProfileRules.normalizeName("   "))
        assertEquals(ProfileRules.MAX_NAME_LENGTH, ProfileRules.normalizeName("a".repeat(40)).length)
    }

    @Test
    fun habitRulesValidatesDraftConstraints() {
        val invalid = HabitDraft(
            id = null,
            title = "   ",
            description = "d".repeat(141),
            category = HabitCategory.HEALTH,
            iconKey = HabitGlyph.WATER.name,
            accentColor = AccentTone.SKY.argb,
            frequency = Frequency.SpecificDays(emptySet()),
            goal = Goal(target = 0, unit = "glasses"),
            reminderMinuteOfDay = null,
            showOnWidget = false,
        )
        val errors = HabitRules.validate(invalid)
        assertTrue(HabitError.TITLE_BLANK in errors)
        assertTrue(HabitError.DESCRIPTION_TOO_LONG in errors)
        assertTrue(HabitError.NO_DAYS_SELECTED in errors)
        assertTrue(HabitError.INVALID_GOAL in errors)
    }

    @Test
    fun journalRulesValidatesContentAndNormalizesTags() {
        assertEquals(ContentError.BLANK, JournalRules.validateContent("  "))
        assertEquals(
            ContentError.TOO_LONG,
            JournalRules.validateContent("x".repeat(JournalRules.MAX_CONTENT_LENGTH + 1)),
        )
        assertNull(JournalRules.validateContent("Short reflection"))
        assertEquals("dev", JournalRules.normalizeTag(" #Dev! "))
        assertNull(JournalRules.normalizeTag("###"))
    }

    @Test
    fun reminderCalculatorReturnsNextScheduledTriggerOrNull() {
        val now = ZonedDateTime.of(2026, 12, 29, 8, 0, 0, 0, ZoneOffset.UTC) // Tuesday
        val habit = Habit(
            id = "h1",
            title = "Stretch",
            description = "",
            category = HabitCategory.HEALTH,
            iconKey = HabitGlyph.STRETCH.name,
            accentColor = AccentTone.MINT.argb,
            frequency = Frequency.SpecificDays(setOf(DayOfWeek.WEDNESDAY)),
            goal = Goal(1, ""),
            reminderMinuteOfDay = 9 * 60,
            showOnWidget = true,
            sortOrder = 0,
            createdAt = now.toInstant(),
            archivedAt = null,
            archiveNote = null,
        )
        val next = ReminderCalculator.nextTrigger(habit, now)
        assertNotNull(next)
        assertEquals(DayOfWeek.WEDNESDAY, next?.dayOfWeek)
        assertEquals(9, next?.hour)

        assertNull(ReminderCalculator.nextTrigger(habit.copy(archivedAt = now.toInstant()), now))
        assertNull(ReminderCalculator.nextTrigger(habit.copy(reminderMinuteOfDay = null), now))
    }

    @Test
    fun ruleBasedInsightGeneratorProducesDeterministicFallback() = runBlocking {
        val generator = RuleBasedInsightGenerator(fixedClock)
        val today = LocalDate.of(2026, 12, 29)
        val window = DateWindow(today.minusDays(6), today)
        val habit = Habit(
            id = "h1",
            title = "Hydration",
            description = "",
            category = HabitCategory.HEALTH,
            iconKey = HabitGlyph.WATER.name,
            accentColor = AccentTone.SKY.argb,
            frequency = Frequency.Daily,
            goal = Goal(5, "glasses"),
            reminderMinuteOfDay = null,
            showOnWidget = true,
            sortOrder = 0,
            createdAt = fixedClock.instant(),
            archivedAt = null,
            archiveNote = null,
        )
        val input = InsightInput(
            window = window,
            adherence = listOf(HabitAdherence(habit, completedDays = 6, expectedDays = 7)),
            entries = listOf(
                JournalEntry("e1", "Great day", MoodScore.VERY_HIGH, listOf("focus"), fixedClock.instant(), today),
            ),
            streak = Streak(current = 4, longest = 6),
        )
        val result = generator.generate(input)
        assertEquals(InsightSource.FALLBACK, result.source)
        assertTrue(result.summaryText.contains("Hydration"))
        assertTrue(result.summaryText.contains("4-day active streak"))
        assertEquals(fixedClock.instant(), result.generatedAt)
    }
}
