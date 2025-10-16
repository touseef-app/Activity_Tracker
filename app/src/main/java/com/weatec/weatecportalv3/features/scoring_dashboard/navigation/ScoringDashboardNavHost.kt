package com.weatec.weatecportalv3.features.scoring_dashboard.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.weatec.weatecportalv3.features.scoring_dashboard.presentation.scoring_dashboard.ScoringDashboardScreen

fun NavGraphBuilder.scoringDashboardNavGraph(
    navController: NavHostController
) {
    navigation<ScoringDashboardGraph>(startDestination = ScoringDashboard) {

        composable<ScoringDashboard> { backStackEntry ->
            ScoringDashboardScreen()
        }

    }

}