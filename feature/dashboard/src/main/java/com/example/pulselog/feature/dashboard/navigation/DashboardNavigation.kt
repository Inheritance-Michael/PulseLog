package com.example.pulselog.feature.dashboard.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
object DashboardRoute

fun NavController.navigateToDashboard(navOptions: NavOptions? = null) {
    navigate(route = DashboardRoute, navOptions = navOptions)
}

fun NavGraphBuilder.dashboardScreen(
    onNewHabit: () -> Unit,
    onEditHabit: (String) -> Unit = {},
    onOpenInsights: () -> Unit,
) {
    composable<DashboardRoute> {
        DashboardRoute(
            onNewHabit = onNewHabit,
            onEditHabit = onEditHabit,
            onOpenInsights = onOpenInsights,
        )
    }
}
