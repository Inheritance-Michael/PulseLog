package com.example.pulselog.di

import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.ai.engine.ModelDownloadState
import com.example.pulselog.core.ai.insight.AdaptiveInsightGenerator
import com.example.pulselog.core.domain.repository.PreferencesRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.Frequency
import com.example.pulselog.core.model.habit.Goal
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitCategory
import com.example.pulselog.core.model.habit.Streak
import com.example.pulselog.core.model.insight.HabitAdherence
import com.example.pulselog.core.model.insight.InsightInput
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.perferences.UserPreferences
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiModuleTest {

    private val today = LocalDate.of(2026, 11, 30)
    private val clock = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

    private class FakeEngine(private val status: AiModelStatus) : GenAiEngine {
        var generateCalls = 0
        override suspend fun checkStatus() = status
        override fun downloadModel(): Flow<ModelDownloadState> = emptyFlow()
        override suspend fun generate(systemInstruction: String, prompt: String): String {
            generateCalls++
            return "SUMMARY: Good week.\nTRENDS:\n- Ran 5 of 7 days.\nACTIONS:\n- Keep it up."
        }
    }

    private val preferences = object : PreferencesRepository {
        override val preferences = flowOf(UserPreferences(aiReflectionsEnabled = true))
        override suspend fun update(transform: (UserPreferences) -> UserPreferences) = Unit
        override suspend fun reset() = Unit
    }

    private val input = InsightInput(
        window = DateWindow(today.minusDays(6), today),
        adherence = listOf(
            HabitAdherence(
                habit = Habit(
                    id = "run", title = "Run", description = "", category = HabitCategory.HEALTH,
                    iconKey = "default", accentColor = 0, frequency = Frequency.Daily, goal = Goal(1, "times"),
                    reminderMinuteOfDay = null, showOnWidget = true, sortOrder = 0,
                    createdAt = Instant.EPOCH, archivedAt = null, archiveNote = null
                ),
                completedDays = 5,
                expectedDays = 7
            )
        ),
        entries = emptyList(),
        streak = Streak(current = 3, longest = 5)
    )

    // Real time on purpose: the production wiring runs inference on Dispatchers.Default, and
    // runTest's virtual clock would skip straight past the 20 s timeout while it waits.
    @Test
    fun `provides the adaptive generator wired to the given engine`() = runBlocking {
        val engine = FakeEngine(AiModelStatus.AVAILABLE)

        val generator = AiModule.provideInsightGenerator(preferences, engine, clock)
        val insight = generator.generate(input)

        assertTrue(generator is AdaptiveInsightGenerator)
        assertEquals(1, engine.generateCalls)
        assertEquals(InsightSource.ON_DEVICE_AI, insight.source)
    }

    @Test
    fun `falls back when the model is unavailable`() = runBlocking {
        val engine = FakeEngine(AiModelStatus.UNAVAILABLE)

        val insight = AiModule.provideInsightGenerator(preferences, engine, clock).generate(input)

        assertEquals(InsightSource.FALLBACK, insight.source)
        assertEquals(0, engine.generateCalls)
    }
}
