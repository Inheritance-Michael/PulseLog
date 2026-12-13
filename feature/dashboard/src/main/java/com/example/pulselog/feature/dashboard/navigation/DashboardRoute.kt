package com.example.pulselog.feature.dashboard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulselog.feature.dashboard.ui.DashboardScreen
import com.example.pulselog.feature.dashboard.ui.DashboardViewModel

@Suppress("ParamsComparedByRef")
@Composable
fun DashboardRoute(
    onNewHabit: () -> Unit,
    onOpenInsights: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNewHabit = onNewHabit,
        onOpenInsights = onOpenInsights,
    )
}