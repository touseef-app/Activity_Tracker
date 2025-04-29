package com.example.weatec.features.dashboard.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.navigation.OpenIncidents

fun NavGraphBuilder.dashboardNavGraph(rootController: NavHostController, navController: NavHostController) {

    navigation<DashboardGraph>(startDestination = DashboardScreen) {
        composable<DashboardScreen> {
            DashboardScreen(
                onOpenIncidentsClicked = {
                    rootController.navigate(OpenIncidents)
                }
            )
        }
    }

}