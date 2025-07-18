package com.example.weatec.features.reports.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.presentation.incident_analysis_report.IncidentAnalysisScreen
import com.example.weatec.features.reports.presentation.reports_list_screen.ReportsListScreen
import com.example.weatec.features.reports.presentation.score_adjustment_analysis.ScoreAdjAnalysisScreen
import kotlinx.serialization.json.Json

fun NavGraphBuilder.reportsNavGraph(
    navController: NavHostController
) {

    navigation<ReportsGraph>(startDestination = ReportTypesList) {

        composable<ReportTypesList> { backStackEntry ->
//            val parentEntry = remember(backStackEntry) {
//                navController.getBackStackEntry(ReportsGraph)
//            }
//            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            ReportsListScreen(
                viewIncidentReport = { request ->
                    navController.navigate(IncidentAnalysis(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewScoreAdjReport = { request ->
                    navController.navigate(ScoreAdjustmentAnalysis(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                }
            )
        }

        composable<IncidentAnalysis> { backStackEntry ->

            IncidentAnalysisScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<ScoreAdjustmentAnalysis> { backStackEntry ->

            ScoreAdjAnalysisScreen(
                onBackClick = { navController.popBackStack() }
            )
        }


        /*dialog<ContactsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ContactsGraph)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: ContactsFilterViewModel = hiltViewModel(parentEntry)

            ContactsFilterScreen(
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value,
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }*/

    }

}