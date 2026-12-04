package com.example.pulselog.feature.dashboard.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.Habit
import com.example.pulselog.core.model.HabitCategory
import com.example.pulselog.core.model.WeeklyInsight
import com.example.pulselog.core.ui.component.PulseLogButton
import com.example.pulselog.core.ui.theme.PulseLogTheme
import com.example.pulselog.feature.dashboard.state.DashboardUiState
import java.time.LocalDate

@Composable
fun DashboardRoute(
    onNavigateToJournal: () -> Unit,
    onNavigateToInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    var uiState by remember { mutableStateOf(sampleDashboardUiState()) }

    DashboardScreen(
        uiState = uiState,
        onToggleHabit = { habitId ->
            val updatedHabits = uiState.habits.map { habit ->
                if (habit.id == habitId) {
                    val nowCompleted = !habit.isCompletedToday
                    val updatedStreak = if (nowCompleted) {
                        habit.currentStreak + 1
                    } else {
                        (habit.currentStreak - 1).coerceAtLeast(0)
                    }
                    habit.copy(
                        isCompletedToday = nowCompleted,
                        currentStreak = updatedStreak,
                        bestStreak = maxOf(habit.bestStreak, updatedStreak)
                    )
                } else {
                    habit
                }
            }
            uiState = uiState.copy(
                habits = updatedHabits,
                completedCount = updatedHabits.count { it.isCompletedToday },
                totalCount = updatedHabits.size,
                currentStreak = updatedHabits.maxOfOrNull { it.currentStreak } ?: 0,
                longestStreak = maxOf(
                    uiState.longestStreak,
                    updatedHabits.maxOfOrNull { it.bestStreak } ?: 0
                )
            )
        },
        onNavigateToJournal = onNavigateToJournal,
        onNavigateToInsights = onNavigateToInsights,
        modifier = modifier
    )
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onToggleHabit: (String) -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToInsights: () -> Unit,
    modifier: Modifier = Modifier,
    onAddHabitClick: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (uiState is DashboardUiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = onAddHabitClick,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 6.dp
                    ),
                    icon = {
                        Icon(
                            imageVector = DashboardIcons.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = "Add Habit",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                )
            }
        },
        bottomBar = {
            DashboardBottomBar(
                onNavigateToJournal = onNavigateToJournal,
                onNavigateToInsights = onNavigateToInsights
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class },
            label = "DashboardStateTransition"
        ) { state ->
            when (state) {
                DashboardUiState.Loading -> {
                    DashboardLoadingContent()
                }

                is DashboardUiState.Error -> {
                    DashboardErrorContent(
                        message = state.message,
                        onRetry = onRetry
                    )
                }

                is DashboardUiState.Success -> {
                    DashboardSuccessContent(
                        uiState = state,
                        onToggleHabit = onToggleHabit,
                        onNavigateToInsights = onNavigateToInsights,
                        onAddHabitClick = onAddHabitClick
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardSuccessContent(
    uiState: DashboardUiState.Success,
    onToggleHabit: (String) -> Unit,
    onNavigateToInsights: () -> Unit,
    onAddHabitClick: () -> Unit
) {
    val effectiveTotalCount = if (uiState.totalCount > 0) {
        uiState.totalCount
    } else {
        uiState.habits.size
    }
    val effectiveCompletedCount = if (uiState.completedCount > 0 || uiState.habits.isEmpty()) {
        uiState.completedCount
    } else {
        uiState.habits.count { it.isCompletedToday }
    }
    val effectiveCurrentStreak = if (uiState.currentStreak > 0) {
        uiState.currentStreak
    } else {
        uiState.habits.maxOfOrNull { it.currentStreak } ?: 0
    }
    val effectiveLongestStreak = if (uiState.longestStreak > 0) {
        uiState.longestStreak
    } else {
        uiState.habits.maxOfOrNull { it.bestStreak } ?: 0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            DashboardHeader(
                userName = uiState.userName,
                completedCount = effectiveCompletedCount,
                totalCount = effectiveTotalCount
            )
        }

        item(key = "progress") {
            DailyProgressCard(
                completedCount = effectiveCompletedCount,
                totalCount = effectiveTotalCount
            )
        }

        item(key = "streaks") {
            StreakStatsRow(
                currentStreak = effectiveCurrentStreak,
                longestStreak = effectiveLongestStreak,
                streakSummary = uiState.streakSummary
            )
        }

        item(key = "weekly_reflection") {
            WeeklyReflectionCard(
                weeklyInsight = uiState.weeklyInsight,
                onNavigateToInsights = onNavigateToInsights
            )
        }

        item(key = "habits_header") {
            Spacer(modifier = Modifier.height(2.dp))
            TodayHabitsHeader(
                completedCount = effectiveCompletedCount,
                totalCount = effectiveTotalCount
            )
        }

        if (uiState.habits.isEmpty()) {
            item(key = "empty_habits") {
                EmptyHabitsCard(onAddHabitClick = onAddHabitClick)
            }
        } else {
            items(
                items = uiState.habits,
                key = { habit -> habit.id }
            ) { habit ->
                HabitCard(
                    habit = habit,
                    onToggle = { onToggleHabit(habit.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun DashboardLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Loading today's pulse…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun DashboardErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Something went wrong",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                PulseLogButton(
                    text = "Try Again",
                    onClick = onRetry
                )
            }
        }
    }
}

private fun sampleDashboardUiState(): DashboardUiState.Success = DashboardUiState.Success(
    userName = "Alex",
    completedCount = 3,
    totalCount = 4,
    currentStreak = 12,
    longestStreak = 28,
    streakSummary = "Best week this month",
    weeklyInsight = WeeklyInsight(
        id = "insight-1",
        startDate = LocalDate.of(2026, 11, 25),
        endDate = LocalDate.of(2026, 12, 1),
        summaryText = "You completed 86% of your morning routines this week, with mindfulness and hydration anchoring your highest-energy days.",
        motivationalQuote = "Small daily pulses compound into lasting rhythm.",
        generatedByAi = true,
        topHabitName = "Morning Meditation"
    ),
    habits = listOf(
        Habit(
            id = "1",
            title = "Morning Meditation",
            description = "10 minutes of quiet breathwork",
            category = HabitCategory.MINDFULNESS,
            colorHex = "#0D9488",
            currentStreak = 12,
            bestStreak = 28,
            isCompletedToday = true
        ),
        Habit(
            id = "2",
            title = "Hydrate 2.5L",
            description = "Track water intake across the day",
            category = HabitCategory.HEALTH,
            colorHex = "#F97316",
            currentStreak = 9,
            bestStreak = 19,
            isCompletedToday = true
        ),
        Habit(
            id = "3",
            title = "Deep Focus Block",
            description = "90 min uninterrupted creative work",
            category = HabitCategory.PRODUCTIVITY,
            colorHex = "#2563EB",
            currentStreak = 5,
            bestStreak = 14,
            isCompletedToday = true
        ),
        Habit(
            id = "4",
            title = "Evening Mobility & Walk",
            description = "20 min stretch or outdoor stroll",
            category = HabitCategory.FITNESS,
            colorHex = "#10B981",
            currentStreak = 4,
            bestStreak = 11,
            isCompletedToday = false
        )
    )
)

@Preview(showBackground = true, name = "Dashboard - Light")
@Composable
private fun DashboardScreenLightPreview() {
    PulseLogTheme(darkTheme = false, dynamicColor = false) {
        DashboardScreen(
            uiState = sampleDashboardUiState(),
            onToggleHabit = {},
            onNavigateToJournal = {},
            onNavigateToInsights = {}
        )
    }
}

@Preview(showBackground = true, name = "Dashboard - Dark")
@Composable
private fun DashboardScreenDarkPreview() {
    PulseLogTheme(darkTheme = true, dynamicColor = false) {
        DashboardScreen(
            uiState = sampleDashboardUiState(),
            onToggleHabit = {},
            onNavigateToJournal = {},
            onNavigateToInsights = {}
        )
    }
}

@Preview(showBackground = true, name = "Dashboard - Empty")
@Composable
private fun DashboardScreenEmptyPreview() {
    PulseLogTheme(darkTheme = false, dynamicColor = false) {
        DashboardScreen(
            uiState = DashboardUiState.Success(
                userName = "Alex",
                habits = emptyList(),
                completedCount = 0,
                totalCount = 0,
                streakSummary = "Ready to start your streak!"
            ),
            onToggleHabit = {},
            onNavigateToJournal = {},
            onNavigateToInsights = {}
        )
    }
}
