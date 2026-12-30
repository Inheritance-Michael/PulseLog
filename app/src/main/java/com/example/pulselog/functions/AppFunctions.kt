package com.example.pulselog.functions

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionIntValueConstraint
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.example.pulselog.core.ai.functions.LogHabitOutcome
import com.example.pulselog.core.ai.functions.PulseLogActions
import com.example.pulselog.core.ai.functions.RecordMoodOutcome
import com.example.pulselog.core.model.journal.ContentError
import com.example.pulselog.core.model.journal.JournalRules
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate

/**
 * PulseLog actions exposed to system assistants (e.g. Gemini) through Android AppFunctions.
 * Everything runs on-device; the assistant calls the app directly.
 *
 * Lives in :app because it is an Android entry point (like an Activity); the behaviour is in
 * :core:ai's [PulseLogActions]. The AppFunctions compiler generates the concrete
 * `PulseLogAppFunctionService` (declared in the app manifest) and `assets/pulselog_app_functions.xml` from this class. The KDoc on each
 * function is published to the assistant as its description, so keep it user-facing.
 *
 * Requires Android 16 (API 36); on older devices the service is never bound.
 */
@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AppFunctionServiceEntryPoint(
    serviceName = "PulseLogAppFunctionService",
    appFunctionXmlFileName = "pulselog_app_functions"
)
abstract class BasePulseLogAppFunctionService : AppFunctionService() {

    private val actions: PulseLogActions by lazy {
        EntryPointAccessors.fromApplication(applicationContext, AppFunctionsEntryPoint::class.java).pulseLogActions()
    }

    /**
     * Marks one of the user's PulseLog habits as done for today, e.g. "log my morning run".
     *
     * @param habitName The name of the habit, as the user said it. Partial names are accepted
     *   when they match exactly one habit.
     * @return The habit that was logged.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun logHabit(habitName: String): LoggedHabit =
        when (val outcome = actions.logHabit(habitName)) {
            is LogHabitOutcome.Logged -> LoggedHabit(
                habitId = outcome.habitId,
                habitTitle = outcome.habitTitle,
                wasAlreadyCompleted = outcome.alreadyCompleted
            )
            is LogHabitOutcome.NotFound -> throw AppFunctionElementNotFoundException(
                if (outcome.available.isEmpty()) {
                    "You have no habits in PulseLog yet. Create one in the app first."
                } else {
                    "No habit matches \"$habitName\". Habits: ${outcome.available.joinToString()}"
                }
            )
            is LogHabitOutcome.Ambiguous -> throw AppFunctionInvalidArgumentException(
                "\"$habitName\" matches several habits: ${outcome.candidates.joinToString()}. Which one?"
            )
            LogHabitOutcome.InvalidName -> throw AppFunctionInvalidArgumentException("Habit name is empty.")
        }

    /**
     * Records how the user feels today in their PulseLog mood journal, e.g. "I'm feeling great".
     *
     * @param moodScore Mood from 1 to 5: 1 = very low, 2 = low, 3 = neutral, 4 = good, 5 = great.
     * @param note Optional short reflection, at most 240 characters.
     * @return The mood that was saved.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun recordMood(
        @AppFunctionIntValueConstraint(enumValues = [1, 2, 3, 4, 5]) moodScore: Int,
        note: String? = null
    ): RecordedMood =
        when (val outcome = actions.recordMood(moodScore, note)) {
            is RecordMoodOutcome.Recorded -> RecordedMood(date = outcome.date, moodScore = outcome.moodScore)
            RecordMoodOutcome.InvalidMood -> throw AppFunctionInvalidArgumentException(
                "Mood score must be between ${PulseLogActions.MIN_MOOD} and ${PulseLogActions.MAX_MOOD}."
            )
            is RecordMoodOutcome.NoteRejected -> throw AppFunctionInvalidArgumentException(
                when (outcome.reason) {
                    ContentError.TOO_LONG -> "Note must be at most ${JournalRules.MAX_CONTENT_LENGTH} characters."
                    ContentError.BLANK -> "Note is empty."
                }
            )
        }
}

/** Gives the system-created AppFunction service access to the Hilt graph. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppFunctionsEntryPoint {
    fun pulseLogActions(): PulseLogActions
}

/** Result of [BasePulseLogAppFunctionService.logHabit]. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class LoggedHabit(
    /** Stable ID of the habit. */
    val habitId: String,
    /** The habit's title. */
    val habitTitle: String,
    /** True if the habit had already been completed today, so nothing changed. */
    val wasAlreadyCompleted: Boolean
)

/** Result of [BasePulseLogAppFunctionService.recordMood]. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class RecordedMood(
    /** The day the mood was saved for. */
    val date: LocalDate,
    /** The saved mood, 1 (very low) to 5 (great). */
    val moodScore: Int
)
