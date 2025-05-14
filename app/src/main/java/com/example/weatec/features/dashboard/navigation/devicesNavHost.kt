package com.example.weatec.features.dashboard.navigation

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.example.weatec.features.incidents.navigation.IncidentCommentsScreen
import com.example.weatec.navigation.OpenIncidents
import kotlin.collections.getOrPut

fun NavGraphBuilder.dashboardNavGraph(rootController: NavHostController, navController: NavHostController) {
    navigation<DashboardGraph>(startDestination = DashboardScreen) {
        composable<DashboardScreen> {
            DashboardScreen(
                onOpenIncidentsClick = {
                    navController.navigate(OpenIncidents)
                },
                onViewCommentsClick = {
                    navController.navigate(IncidentCommentsScreen)
                }
            )
        }

        composable<OpenIncidents> {
            OpenIncidentsScreen(
                onBackClick = {
                    navController.popBackStack()
                })
        }
    }

}