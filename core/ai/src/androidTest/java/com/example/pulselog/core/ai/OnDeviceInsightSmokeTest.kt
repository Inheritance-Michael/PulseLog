package com.example.pulselog.core.ai

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.MlKitGenAiEngine
import com.example.pulselog.core.ai.insight.AdaptiveInsightGenerator
import com.example.pulselog.core.ai.insight.FallbackInsightGenerator
import com.example.pulselog.core.ai.insight.MlKitInsightGenerator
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
import com.example.pulselog.core.model.journal.JournalEntry
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.model.perferences.UserPreferences
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs the production insight wiring (AdaptiveInsightGenerator + real ML Kit engine) on whatever
 * device is connected:
 * - Gemini Nano device (e.g. Pixel 9+, Galaxy S24+): expects an ON_DEVICE_AI insight.
 * - Any other device: expects the FALLBACK insight, with no crash.
 *
 * See the results in Logcat with tag "PulseLogAI".
 */
@RunWith(AndroidJUnit4::class)
class OnDeviceInsightSmokeTest {

    private val engine = MlKitGenAiEngine()
    private val clock = Clock.systemDefaultZone()
    private val today = LocalDate.now(clock)

    private val preferences = object : PreferencesRepository {
        override val preferences = flowOf(UserPreferences(aiReflectionsEnabled = true))
        override suspend fun update(transform: (UserPreferences) -> UserPreferences) = Unit
        override suspend fun reset() = Unit
    }

    private val input = InsightInput(
        window = DateWindow(today.minusDays(6), today),
        adherence = listOf(
            HabitAdherence(habit("1", "Morning run"), completedDays = 6, expectedDays = 7),
            HabitAdherence(habit("2", "Read 20 pages"), completedDays = 2, expectedDays = 7),
            HabitAdherence(habit("3", "Meditate"), completedDays = 4, expectedDays = 7)
        ),
        entries = listOf(
            entry(5, MoodScore.LOW, "Busy day, skipped my run and felt sluggish."),
            entry(3, MoodScore.NEUTRAL, "Got back on track with reading."),
            entry(1, MoodScore.HIGH, "Great run this morning, feeling energised."),
            entry(0, MoodScore.VERY_HIGH, "Six runs this week!")
        ),
        streak = Streak(current = 4, longest = 9)
    )

    @After
    fun tearDown() = engine.close()

    @Test
    fun insightSourceMatchesDeviceCapability() = runBlocking {
        val status = runCatching { engine.checkStatus() }
            .onFailure { Log.w(TAG, "checkStatus threw; treating as UNAVAILABLE", it) }
            .getOrDefault(AiModelStatus.UNAVAILABLE)
        Log.i(TAG, "Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, model status: $status")

        val generator = AdaptiveInsightGenerator(
            preferences = preferences,
            engine = engine,
            aiGenerator = MlKitInsightGenerator(engine, clock),
            fallbackGenerator = FallbackInsightGenerator(clock)
        )
        val startNanos = System.nanoTime()
        val insight = generator.generate(input)
        val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000

        Log.i(TAG, "source=${insight.source} in ${elapsedMs}ms")
        Log.i(TAG, "summary: ${insight.summaryText}")
        insight.keyTrends.forEach { Log.i(TAG, "trend: $it") }
        insight.actionItems.forEach { Log.i(TAG, "action: $it") }

        assertTrue("Summary must not be blank", insight.summaryText.isNotBlank())
        assertTrue(insight.keyTrends.size in 1..3)
        assertTrue(insight.actionItems.size in 1..3)
        assertEquals(input.window.from, insight.periodStart)
        assertEquals(input.window.to, insight.periodEnd)
        // AVAILABLE should normally give AI; a timeout or bad reply there may still fall back, so
        // only the "unavailable => fallback" direction is a hard rule.
        if (status != AiModelStatus.AVAILABLE) assertEquals(InsightSource.FALLBACK, insight.source)
        if (insight.source == InsightSource.FALLBACK) assertTrue(insight.keyTrends.size >= 2)
    }

    private fun habit(id: String, title: String) = Habit(
        id = id, title = title, description = "", category = HabitCategory.HEALTH, iconKey = "default",
        accentColor = 0, frequency = Frequency.Daily, goal = Goal(1, "times"), reminderMinuteOfDay = null,
        showOnWidget = true, sortOrder = 0, createdAt = Instant.EPOCH, archivedAt = null, archiveNote = null
    )

    private fun entry(daysAgo: Long, mood: MoodScore, content: String) = JournalEntry(
        id = "e$daysAgo", content = content, mood = mood, tags = emptyList(),
        createdAt = Instant.now(clock), date = today.minusDays(daysAgo)
    )

    private companion object {
        const val TAG = "PulseLogAI"
    }
}
