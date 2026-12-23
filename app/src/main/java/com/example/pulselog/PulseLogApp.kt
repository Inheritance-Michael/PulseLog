package com.example.pulselog

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pulselog.core.model.perferences.Avatar
import com.example.pulselog.core.model.perferences.UserProfile
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.component.ProfileSheet
import com.example.pulselog.core.ui.drawableRes
import com.example.pulselog.feature.dashboard.editor.habitEditorScreen
import com.example.pulselog.feature.dashboard.editor.navigateToHabitEditor
import com.example.pulselog.feature.dashboard.navigation.DashboardRoute
import com.example.pulselog.feature.dashboard.navigation.dashboardScreen
import com.example.pulselog.feature.insights.navigation.InsightsRoute
import com.example.pulselog.feature.insights.navigation.insightsScreen
import com.example.pulselog.feature.journal.navigation.JournalRoute
import com.example.pulselog.feature.journal.navigation.journalScreen
import com.example.pulselog.ui.archive.archiveScreen
import com.example.pulselog.ui.archive.navigateToArchive
import com.example.pulselog.ui.settings.navigateToSettings
import com.example.pulselog.ui.settings.settingsScreen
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseLogApp(
    profile: UserProfile,
    onSaveProfile: (String, Avatar) -> Unit,
) {
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination
    val showChrome = TopLevelDestination.entries.any { destination.isIn(it) }
    var showProfileSheet by rememberSaveable { mutableStateOf(false) }

    val navigateToTopLevel: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            if (showChrome) {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(end = 4.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(PulseIcons.Shield),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = stringResource(R.string.badge_local),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                        IconButton(onClick = { showProfileSheet = true }) {
                            Image(
                                painter = painterResource(profile.avatar.drawableRes()),
                                contentDescription = stringResource(R.string.open_profile_cd),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape),
                            )
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (showChrome) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { top ->
                        NavigationBarItem(
                            selected = destination.isIn(top),
                            onClick = { navigateToTopLevel(top.route) },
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
                onNewHabit = { navController.navigateToHabitEditor() },
                onEditHabit = { id -> navController.navigateToHabitEditor(id) },
                onOpenInsights = { navigateToTopLevel(InsightsRoute) },
            )
            habitEditorScreen(onBack = { navController.popBackStack() })
            journalScreen(onBackClick = { navController.popBackStack() })
            insightsScreen(onBackClick = { navController.popBackStack() })
            archiveScreen(onBack = { navController.popBackStack() })
            settingsScreen(onBack = { navController.popBackStack() })
        }
    }

    if (showProfileSheet) {
        ProfileSheet(
            profile = profile,
            onSave = onSaveProfile,
            onOpenSettings = { navController.navigateToSettings() },
            onOpenArchive = { navController.navigateToArchive() },
            onDismiss = { showProfileSheet = false },
        )
    }
}
