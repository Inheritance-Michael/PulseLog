package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.domain.repository.ReminderScheduler
import com.example.pulselog.core.domain.repository.WidgetRefresher
import com.example.pulselog.core.domain.usecase.util.SaveHabitResult
import com.example.pulselog.core.model.habit.Habit
import com.example.pulselog.core.model.habit.HabitDraft
import com.example.pulselog.core.model.habit.HabitRules
import java.time.Clock
import java.util.UUID
import javax.inject.Inject

class SaveHabit @Inject constructor(
    private val habits: HabitRepository,
    private val reminders: ReminderScheduler,
    private val widgetRefresher: WidgetRefresher,
    private val clock: Clock,
) {
    suspend operator fun invoke(draft: HabitDraft): SaveHabitResult {
        val errors = HabitRules.validate(draft)
        if (errors.isNotEmpty()) return SaveHabitResult.Invalid(errors)

        val existing = draft.id?.let { habits.getHabit(it) }
        val habit = Habit(
            id = existing?.id ?: UUID.randomUUID().toString(),
            title = draft.title.trim(),
            description = draft.description.trim(),
            category = draft.category,
            iconKey = draft.iconKey,
            accentColor = draft.accentColor,
            frequency = draft.frequency,
            goal = draft.goal,
            reminderMinuteOfDay = draft.reminderMinuteOfDay,
            showOnWidget = draft.showOnWidget,
            sortOrder = existing?.sortOrder ?: habits.nextSortOrder(),
            createdAt = existing?.createdAt ?: clock.instant(),
            archivedAt = existing?.archivedAt,
            archiveNote = existing?.archiveNote,
        )

        habits.saveHabit(habit)
        reminders.schedule(habit)
        widgetRefresher.refresh()
        return SaveHabitResult.Saved(habit.id)
    }
}