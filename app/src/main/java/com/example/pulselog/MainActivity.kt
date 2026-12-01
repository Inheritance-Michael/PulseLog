package com.example.pulselog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.pulselog.core.ui.theme.PulseLogTheme
import com.example.pulselog.feature.dashboard.navigation.DashboardRoute
import com.example.pulselog.feature.dashboard.navigation.dashboardScreen
import com.example.pulselog.feature.insights.navigation.insightsScreen
import com.example.pulselog.feature.insights.navigation.navigateToInsights
import com.example.pulselog.feature.journal.navigation.journalScreen
import com.example.pulselog.feature.journal.navigation.navigateToJournal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulseLogTheme(dynamicColor = false) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = DashboardRoute
                ) {
                    dashboardScreen(
                        onNavigateToJournal = { navController.navigateToJournal() },
                        onNavigateToInsights = { navController.navigateToInsights() }
                    )
                    journalScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                    insightsScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
