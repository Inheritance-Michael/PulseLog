package com.example.pulselog.feature.dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.perferences.HapticStrength
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.CategoryChips
import com.example.pulselog.core.ui.component.CompletionCard
import com.example.pulselog.core.ui.component.EmptyHabits
import com.example.pulselog.core.ui.component.FirstRunHabits
import com.example.pulselog.core.ui.component.HabitCard
import com.example.pulselog.core.ui.component.ReflectionCard
import com.example.pulselog.core.ui.component.StreakCard
import com.example.pulselog.core.ui.component.WeekStrip
import com.example.pulselog.feature.dashboard.R
import com.example.pulselog.feature.dashboard.event.DashboardEvent
import com.example.pulselog.feature.dashboard.state.DashboardUiState
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DashboardScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    onNewHabit: () -> Unit,
    onEditHabit: (String) -> Unit,
    onOpenInsights: () -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewHabit,
                icon = { Icon(painterResource(PulseIcons.Add), contentDescription = null) },
                text = { Text(stringResource(R.string.dashboard_new_habit)) },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { paddingValues ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            when (state) {
                DashboardUiState.Error -> Text(
                    stringResource(R.string.dashboard_error),
                    modifier = Modifier.align(Alignment.Center),
                )
                DashboardUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is DashboardUiState.Success -> DashboardContent(
                    state = state,
                    onEvent = onEvent,
                    onNewHabit = onNewHabit,
                    onEditHabit = onEditHabit,
                    onOpenInsights = onOpenInsights,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    state: DashboardUiState.Success,
    onEvent: (DashboardEvent) -> Unit,
    onNewHabit: () -> Unit,
    onEditHabit: (String) -> Unit,
    onOpenInsights: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var isReordering by rememberSaveable { mutableStateOf(false) }
    var draftOrder by remember(state.habits, isReordering) {
        mutableStateOf(state.habits)
    }

    val performCheckHaptic: () -> Unit = {
        when (state.haptics) {
            HapticStrength.OFF -> Unit
            HapticStrength.SUBTLE -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            HapticStrength.MEDIUM -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
            HapticStrength.HEAVY -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val title = remember(state.selectedDate) {
                    state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
                }
                Text(title, style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        painter = painterResource(PulseIcons.Calendar),
                        contentDescription = stringResource(R.string.dashboard_pick_date_cd),
                    )
                }
            }
        }
        item {
            WeekStrip(
                cells = state.weekStrip,
                selected = state.selectedDate,
                today = state.today,
                onSelect = { onEvent(DashboardEvent.SelectDate(it)) },
            )
        }
        if (!state.hasAnyHabits) {
            item {
                FirstRunHabits(
                    onNewHabit = onNewHabit,
                    onAdoptBlueprint = { onEvent(DashboardEvent.AdoptBlueprint(it)) },
                )
            }
            item { ReflectionCard(state.latestInsight, state.header.calibration, onOpenInsights) }
        } else {
            item { CompletionCard(state.summary) }
            item { StreakCard(state.header) }
            item { ReflectionCard(state.latestInsight, state.header.calibration, onOpenInsights) }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(
                            R.string.dashboard_habits_header,
                            state.summary.done,
                            state.summary.total,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (state.habits.size > 1 && state.selectedCategory == null) {
                        TextButton(
                            onClick = {
                                if (isReordering) {
                                    onEvent(DashboardEvent.ReorderHabits(draftOrder.map { it.habit.id }))
                                    isReordering = false
                                } else {
                                    draftOrder = state.habits
                                    isReordering = true
                                }
                            },
                        ) {
                            Text(
                                stringResource(
                                    if (isReordering) {
                                        R.string.dashboard_done_reordering
                                    } else {
                                        R.string.dashboard_edit_order
                                    },
                                ),
                            )
                        }
                    }
                }
            }
            if (state.categories.size > 1 && !isReordering) {
                item {
                    CategoryChips(state.categories, state.selectedCategory) {
                        onEvent(DashboardEvent.SelectCategory(it))
                    }
                }
            }
            val displayList = if (isReordering) draftOrder else state.habits
            if (displayList.isEmpty()) {
                item { EmptyHabits(onNewHabit) }
            }
            itemsIndexed(displayList, key = { _, item -> item.habit.id }) { index, item ->
                HabitCard(
                    item = item,
                    onToggle = {
                        performCheckHaptic()
                        onEvent(DashboardEvent.ToggleHabit(item.habit.id))
                    },
                    onClick = { onEditHabit(item.habit.id) },
                    onSetProgress = { newProgress ->
                        performCheckHaptic()
                        onEvent(DashboardEvent.SetProgress(item.habit.id, newProgress))
                    },
                    isReordering = isReordering,
                    canMoveUp = index > 0,
                    canMoveDown = index < displayList.lastIndex,
                    onMoveUp = {
                        if (index > 0) {
                            draftOrder = draftOrder.toMutableList().apply {
                                val moved = removeAt(index)
                                add(index - 1, moved)
                            }
                        }
                    },
                    onMoveDown = {
                        if (index < draftOrder.lastIndex) {
                            draftOrder = draftOrder.toMutableList().apply {
                                val moved = removeAt(index)
                                add(index + 1, moved)
                            }
                        }
                    },
                )
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = state.selectedDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onEvent(DashboardEvent.SelectDate(picked))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(stringResource(R.string.dashboard_date_picker_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.dashboard_date_picker_cancel))
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
