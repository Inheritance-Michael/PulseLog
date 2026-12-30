package com.example.pulselog.feature.dashboard.editor

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data class HabitEditorRoute(val habitId: String? = null)

fun NavController.navigateToHabitEditor(habitId: String? = null) {
    navigate(route = HabitEditorRoute(habitId = habitId))
}

fun NavGraphBuilder.habitEditorScreen(
    onBack: () -> Unit,
) {
    composable<HabitEditorRoute> {
        HabitEditorScreenRoot(onBack = onBack)
    }
}
