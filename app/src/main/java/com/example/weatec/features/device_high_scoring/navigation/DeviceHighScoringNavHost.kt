package com.example.weatec.features.device_high_scoring.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.device_high_scoring.presentation.DeviceHighScoringListScreen

fun NavGraphBuilder.deviceHighScoringNavGraph(
    navController: NavHostController
) {
    navigation<DevicesHighScoringGraph>(startDestination = DevicesHighScoring) {
        composable<DevicesHighScoring> { backStackEntry ->
            DeviceHighScoringListScreen()
        }
    }

}