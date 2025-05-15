package com.example.weatec.features.dashboard.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.LocalActivity
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardViewModel
import com.example.weatec.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.example.weatec.features.incidents.navigation.IncidentCommentsScreen
import com.example.weatec.navigation.OpenIncidents

fun NavGraphBuilder.dashboardTabNavGraph(
    rootController: NavHostController
) {
    navigation<DashboardGraph>(startDestination = DashboardScreen) {
        composable<DashboardScreen> {
            val viewModel: DashboardViewModel = hiltViewModel(LocalActivity.current)
            DashboardScreen(
                viewModel,
                onOpenIncidentsClick = {
                rootController.navigate(OpenIncidents)
            }, onViewCommentsClick = {
                rootController.navigate(IncidentCommentsScreen)
            })
        }
    }

}

fun NavGraphBuilder.dashboardNavGraph(navController: NavHostController) {
    navigation<DashboardGraph>(startDestination = OpenIncidents) {
        composable<OpenIncidents> {
            OpenIncidentsScreen(
                onBackClick = {
                    navController.popBackStack()
                })
        }
    }

}