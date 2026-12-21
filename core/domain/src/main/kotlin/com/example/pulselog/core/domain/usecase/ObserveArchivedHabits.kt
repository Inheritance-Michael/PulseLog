package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.model.common.DateWindow
import com.example.pulselog.core.model.habit.ArchivedHabit
import com.example.pulselog.core.model.habit.StreakCalculator
import com.example.pulselog.core.model.insight.HabitAdherence
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import javax.inject.Inject

class ObserveArchivedHabits @Inject constructor(
    private val habits: HabitRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<ArchivedHabit>> =
        combine(habits.observeArchivedHabits(), habits.observeArchivedCompletedDays()) { archived, doneByHabit ->
            archived.map { habit ->
                val done = doneByHabit[habit.id].orEmpty()
                val start = habit.createdAt.atZone(clock.zone).toLocalDate()
                val end = maxOf(start, (habit.archivedAt ?: clock.instant()).atZone(clock.zone).toLocalDate())
                val traceStart = maxOf(start, end.minusDays(59))
                ArchivedHabit(
                    habit = habit,
                    totalSessions = done.size,
                    longestStreak = StreakCalculator.compute(done, end, habit.frequency::isScheduledOn).longest,
                    consistency = HabitAdherence(
                        habit,
                        done.size,
                        habit.frequency.expectedCompletions(DateWindow(start, end)),
                    ).rate,
                    traceWindow = DateWindow(traceStart, end),
                    traceDone = done.filter { it >= traceStart }.toSet(),
                )
            }
        }
}