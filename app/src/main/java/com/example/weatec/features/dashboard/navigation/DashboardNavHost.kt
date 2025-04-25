package com.example.weatec.features.dashboard.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.navigation.tabs.Dashboard

fun NavGraphBuilder.dashboardNavGraph(
    navController: NavHostController
) {
    navigation(
        startDestination = DashboardScreen.route, route = Dashboard.route
    ) {
        composable(DashboardScreen.route) {
            DashboardScreen()
        }

    }
}