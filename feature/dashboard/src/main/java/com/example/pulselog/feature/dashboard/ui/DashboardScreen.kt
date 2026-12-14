package com.example.pulselog.feature.dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.CategoryChips
import com.example.pulselog.core.ui.component.CompletionCard
import com.example.pulselog.core.ui.component.EmptyHabits
import com.example.pulselog.core.ui.component.HabitCard
import com.example.pulselog.core.ui.component.ReflectionCard
import com.example.pulselog.core.ui.component.StreakCard
import com.example.pulselog.core.ui.component.WeekStrip
import com.example.pulselog.feature.dashboard.event.DashboardEvent
import com.example.pulselog.feature.dashboard.state.DashboardUiState
import java.time.format.DateTimeFormatter
import java.util.Locale



@Composable
internal fun DashboardScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    onNewHabit: () -> Unit,
    onOpenInsights: () -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewHabit,
                icon = {
                    Icon(painterResource(PulseIcons.Add), contentDescription = null )
                },
                text = {
                    Text("New Habit")
                }
            )
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues)){
            when(state){
                DashboardUiState.Error -> Text(
                    "Something went wrong loading your habits."
                )
                DashboardUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is DashboardUiState.Success -> DashboardContent(state, onEvent, onNewHabit, onOpenInsights)
            }
        }
    }
}

@Suppress("ParamsComparedByRef")
@Composable
fun DashboardContent(
    state: DashboardUiState.Success,
    onEvent: (DashboardEvent) -> Unit,
    onNewHabit: () -> Unit,
    onOpenInsights: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp), // clear the FAB
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            val title = remember(state.selectedDate) {
                state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
            }
            Text(title, style = MaterialTheme.typography.headlineSmall)
        }
        item {
            WeekStrip(
                cells = state.weekStrip,
                selected = state.selectedDate,
                today = state.today,
                onSelect = { onEvent(DashboardEvent.SelectDate(it)) },
            )
        }
        item { CompletionCard(state.summary) }
        item { StreakCard(state.header) }
        item { ReflectionCard(state.latestInsight, state.header.calibration, onOpenInsights) }
        item {
            Text(
                "Habits · ${state.summary.done}/${state.summary.total} done",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (state.categories.size > 1) {
            item {
                CategoryChips(state.categories, state.selectedCategory) {
                    onEvent(DashboardEvent.SelectCategory(it))
                }
            }
        }
        if (state.habits.isEmpty()) {
            item { EmptyHabits(onNewHabit) }
        }
        items(state.habits, key = { it.habit.id }) { item ->
            HabitCard(item) { onEvent(DashboardEvent.ToggleHabit(item.habit.id)) }
        }
    }
}
