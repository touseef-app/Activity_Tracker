package com.example.weatec.features.dashboard.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen

fun NavGraphBuilder.dashboardNavGraph() {

    navigation<DashboardGraph>(startDestination = DashboardScreen) {
        composable<DashboardScreen> { DashboardScreen() }
    }

//    navigation(
//        startDestination = DashboardScreen.route,
//        route = Dashboard.route
//    ) {
//        composable(Dashboard.route) {
//            DashboardScreen()
//        }
//    }
}