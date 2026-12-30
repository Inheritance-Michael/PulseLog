package com.example.pulselog.core.domain.usecase

import com.example.pulselog.core.domain.repository.HabitRepository
import com.example.pulselog.core.model.habit.TodayOverview
import com.example.pulselog.core.model.habit.TodaySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class ObserveToday @Inject constructor(
    private val habits: HabitRepository,
) {
    operator fun invoke(data: LocalDate): Flow<TodayOverview> {
        return habits.observeToday(data).map { all ->
            val scheduled = all.filter { it.habit.frequency.isScheduledOn(data) }
            TodayOverview(
                items = scheduled,
                summary = TodaySummary(
                    done = scheduled.count { it.isCompleted },
                    total = scheduled.size,
                ),
                hasAnyHabits = all.isNotEmpty(),
            )
        }
    }
}
