package com.example.weatec.features.dashboard.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.LocalActivity
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardViewModel
import com.example.weatec.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.example.weatec.features.incidents.navigation.IncidentComments
import com.example.weatec.navigation.OpenIncidents
import com.example.weatec.navigation.TabsNav

fun NavGraphBuilder.dashboardTabNavGraph(
    rootController: NavHostController
) {
    navigation<DashboardGraph>(startDestination = Dashboard) {
        composable<Dashboard> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: DashboardViewModel = hiltViewModel(parentEntry)
            DashboardScreen(
                viewModel,
                onOpenIncidentsClick = {
                rootController.navigate(OpenIncidents)
            }, onViewCommentsClick = {
                rootController.navigate(IncidentComments)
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