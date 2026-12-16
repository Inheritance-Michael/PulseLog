package com.example.pulselog.core.ai.functions

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionIntValueConstraint
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionNotSupportedException
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.example.pulselog.core.ai.di.AppFunctionsEntryPoint
import dagger.hilt.android.EntryPointAccessors
import java.time.LocalDate

/**
 * PulseLog actions exposed to system assistants (e.g. Gemini) through Android AppFunctions.
 *
 * The AppFunctions compiler generates the concrete `PulseLogAppFunctionService` (declared in this
 * module's manifest) and `assets/pulselog_app_functions.xml` from this class. The KDoc on each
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

    private val actions: PulseLogActions? by lazy {
        EntryPointAccessors.fromApplication(applicationContext, AppFunctionsEntryPoint::class.java)
            .dataSource()
            .map { PulseLogActions(it) }
            .orElse(null)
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
        when (val result = requireActions().logHabit(habitName)) {
            is LogHabitResult.Logged -> LoggedHabit(
                habitId = result.habit.id,
                habitTitle = result.habit.title,
                wasAlreadyCompleted = result.alreadyCompleted
            )
            is LogHabitResult.NotFound -> throw AppFunctionElementNotFoundException(
                "No habit matches \"$habitName\". Habits: ${result.available.joinToString()}"
            )
            is LogHabitResult.Ambiguous -> throw AppFunctionInvalidArgumentException(
                "\"$habitName\" matches several habits: ${result.candidates.joinToString()}. Which one?"
            )
            LogHabitResult.InvalidName -> throw AppFunctionInvalidArgumentException("Habit name is empty.")
        }

    /**
     * Records how the user feels today in their PulseLog mood journal, e.g. "I'm feeling great".
     *
     * @param moodScore Mood from 1 to 5: 1 = very low, 2 = low, 3 = neutral, 4 = good, 5 = great.
     * @param note Optional short reflection, at most 280 characters.
     * @return The mood that was saved.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun recordMood(
        @AppFunctionIntValueConstraint(enumValues = [1, 2, 3, 4, 5]) moodScore: Int,
        note: String?
    ): RecordedMood =
        when (val result = requireActions().recordMood(moodScore, note)) {
            is RecordMoodResult.Recorded -> RecordedMood(date = result.date, moodScore = result.moodScore)
            RecordMoodResult.InvalidMood -> throw AppFunctionInvalidArgumentException(
                "Mood score must be between ${PulseLogActions.MIN_MOOD} and ${PulseLogActions.MAX_MOOD}."
            )
            RecordMoodResult.NoteTooLong -> throw AppFunctionInvalidArgumentException(
                "Note must be at most ${PulseLogActions.MAX_NOTE_LENGTH} characters."
            )
        }

    private fun requireActions(): PulseLogActions =
        actions ?: throw AppFunctionNotSupportedException("PulseLog data storage is not available yet.")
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
