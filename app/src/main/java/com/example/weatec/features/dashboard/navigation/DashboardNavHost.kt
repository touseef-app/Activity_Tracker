package com.example.weatec.features.dashboard.navigation

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.navigation.OpenIncidents
import kotlin.collections.getOrPut

fun NavGraphBuilder.dashboardNavGraph(scrollStates:  MutableMap<String, LazyListState>, rootController: NavHostController, navController: NavHostController) {

    navigation<DashboardGraph>(startDestination = DashboardScreen) {
        composable<DashboardScreen> {
            val scrollStateTab = scrollStates.getOrPut(DashboardGraph.toString()) { rememberLazyListState() }
            DashboardScreen(
                scrollState = scrollStateTab,
                onOpenIncidentsClick = {
                    rootController.navigate(OpenIncidents)
                }
            )
        }
    }

}