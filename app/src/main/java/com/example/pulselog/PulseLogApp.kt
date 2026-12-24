package com.example.pulselog

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.feature.dashboard.navigation.DashboardRoute
import com.example.pulselog.feature.dashboard.navigation.dashboardScreen
import com.example.pulselog.feature.insights.navigation.InsightsRoute
import com.example.pulselog.feature.insights.navigation.insightsScreen
import com.example.pulselog.feature.journal.navigation.JournalRoute
import com.example.pulselog.feature.journal.navigation.journalScreen
import kotlin.reflect.KClass

private enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    TODAY(DashboardRoute, DashboardRoute::class, R.string.nav_today, PulseIcons.Today),
    JOURNAL(JournalRoute, JournalRoute::class, R.string.nav_journal, PulseIcons.Journal),
    INSIGHTS(InsightsRoute, InsightsRoute::class, R.string.nav_insight, PulseIcons.Insights),
}

private fun NavDestination?.isIn(top: TopLevelDestination) =
    this?.hierarchy?.any { it.hasRoute(top.routeClass) } == true

@Composable
fun PulseLogApp() {
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination
    // Editor and detail screens hide the bar; only the 3 top-level tabs show it
    val showBottomBar = TopLevelDestination.entries.any { destination.isIn(it) }

    val navigateToTopLevel: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { top ->
                        NavigationBarItem(
                            selected = destination.isIn(top),
                            onClick = { navigateToTopLevel(top.route) },
                            // null description: the label already announces it, so no double reading
                            icon = { Icon(painterResource(top.icon), contentDescription = null) },
                            label = { Text(stringResource(top.label)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DashboardRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            dashboardScreen(
                onNavigateToJournal = { navigateToTopLevel(JournalRoute) },
                onNavigateToInsights = { navigateToTopLevel(InsightsRoute) },
            )
            journalScreen(onBackClick = { navController.popBackStack() })
            insightsScreen(onBackClick = { navController.popBackStack() })
        }
    }
}