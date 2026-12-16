package com.example.pulselog.core.ai

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pulselog.core.ai.engine.AiModelStatus
import com.example.pulselog.core.ai.engine.MlKitGenAiEngine
import com.example.pulselog.core.model.Habit
import com.example.pulselog.core.model.JournalEntry
import com.example.pulselog.core.model.MoodScore
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs the real ML Kit / AICore path on whatever device is connected.
 *
 * - Gemini Nano device (e.g. Pixel 9+, Galaxy S24+): expects an AI-generated insight.
 * - Any other device: expects the rule-based fallback, with no crash.
 *
 * See the results in Logcat with tag "PulseLogAI".
 */
@RunWith(AndroidJUnit4::class)
class OnDeviceInsightSmokeTest {

    private val engine = MlKitGenAiEngine()

    private val today = LocalDate.now()
    private val habits = listOf(
        Habit(id = "1", title = "Morning run", currentStreak = 5, bestStreak = 8, isCompletedToday = true),
        Habit(id = "2", title = "Read 20 pages", currentStreak = 2, bestStreak = 10),
        Habit(id = "3", title = "Meditate", currentStreak = 0, bestStreak = 3)
    )
    private val entries = listOf(
        JournalEntry("a", today.minusDays(5), MoodScore.LOW, "Busy day, skipped my run and felt sluggish."),
        JournalEntry("b", today.minusDays(3), MoodScore.NEUTRAL, "Got back on track with reading."),
        JournalEntry("c", today.minusDays(1), MoodScore.GOOD, "Great run this morning, feeling energised."),
        JournalEntry("d", today, MoodScore.GREAT, "Five days of running in a row!")
    )

    @After
    fun tearDown() = engine.close()

    @Test
    fun weeklyInsightMatchesDeviceCapability() = runBlocking {
        val status = runCatching { engine.checkStatus() }
            .onFailure { Log.w(TAG, "checkStatus threw; treating as UNAVAILABLE", it) }
            .getOrDefault(AiModelStatus.UNAVAILABLE)
        Log.i(TAG, "Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, model status: $status")

        val startNanos = System.nanoTime()
        val insight = MlKitInsightGenerator(engine = engine).generateWeeklyInsight(habits, entries)
        val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000

        Log.i(TAG, "generatedByAi=${insight.generatedByAi} in ${elapsedMs}ms")
        Log.i(TAG, "summary: ${insight.summaryText}")
        Log.i(TAG, "quote: ${insight.motivationalQuote}")

        assertTrue("Summary must not be blank", insight.summaryText.isNotBlank())
        assertEquals("Morning run", insight.topHabitName)
        // On a Gemini Nano device, AVAILABLE should yield an AI insight. Everything else must fall back.
        assertEquals(status == AiModelStatus.AVAILABLE, insight.generatedByAi)
    }

    private companion object {
        const val TAG = "PulseLogAI"
    }
}
