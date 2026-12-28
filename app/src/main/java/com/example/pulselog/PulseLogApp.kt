package com.example.pulselog

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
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
import com.example.pulselog.core.ui.component.PulseBadge
import com.example.pulselog.core.ui.component.ProfileSheet
import com.example.pulselog.core.ui.drawableRes
import com.example.pulselog.core.ui.theme.PulseTheme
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

@Composable
fun PulseLogApp(
    profile: UserProfile,
    onSaveProfile: (String, Avatar) -> Unit,
) {
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination
    val showChrome = TopLevelDestination.entries.any { destination.isIn(it) }
    var showProfileSheet by rememberSaveable { mutableStateOf(false) }
    val tokens = PulseTheme.tokens

    val navigateToTopLevel: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showChrome) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.statusBarsPadding(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PulseBadge(
                                text = stringResource(R.string.badge_local),
                                containerColor = tokens.deepTeal.copy(alpha = 0.7f),
                                contentColor = MaterialTheme.colorScheme.primary,
                                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                leadingIconRes = PulseIcons.Shield,
                            )
                            IconButton(
                                onClick = { showProfileSheet = true },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Image(
                                    painter = painterResource(profile.avatar.drawableRes()),
                                    contentDescription = stringResource(R.string.open_profile_cd),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                            CircleShape,
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (showChrome) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    Column {
                        HorizontalDivider(color = tokens.cardBorder, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            TopLevelDestination.entries.forEach { top ->
                                val selected = destination.isIn(top)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Tab) { navigateToTopLevel(top.route) }
                                        .padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (selected) tokens.deepTeal else Color.Transparent)
                                            .padding(horizontal = 20.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(top.icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp),
                                            tint = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                    Text(
                                        text = stringResource(top.label),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }
                        }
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
