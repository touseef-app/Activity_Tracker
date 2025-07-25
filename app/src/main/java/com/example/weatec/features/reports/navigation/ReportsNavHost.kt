package com.example.weatec.features.reports.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.presentation.alternate_incident_notification.AlternateIncidentScreen
import com.example.weatec.features.reports.presentation.current_user_report.CurrentOrNewUserReportScreen
import com.example.weatec.features.reports.presentation.incident_analysis_report.IncidentAnalysisScreen
import com.example.weatec.features.reports.presentation.processed_incidents.ProcessedIncidentsScreen
import com.example.weatec.features.reports.presentation.reports_list_screen.ReportsListScreen
import com.example.weatec.features.reports.presentation.reviews_by_congregation.ReviewsByCongregationScreen
import com.example.weatec.features.reports.presentation.score_adjustment_analysis.ScoreAdjAnalysisScreen
import com.example.weatec.features.reports.presentation.system_report.SystemReportScreen
import com.example.weatec.features.reports.presentation.users_list.UsersListScreen
import com.example.weatec.features.reports.presentation.wmrc_time_report.WmrcResponseTimeScreen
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
                },
                viewWmrcResponseTimeReport = { request ->
                    navController.navigate(WmrcResponseTime(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewUsersList = { request ->
                    navController.navigate(UserListReport(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewReviewsByCongregation = { request ->
                    navController.navigate(ReviewsByCongregation(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewProcessedIncidents = { request ->
                    navController.navigate(ProcessedIncidents(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewCurrentUserReport = { request ->
                    navController.navigate(CurrentOrNewUserReport(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewNewUserReport = { request ->
                    navController.navigate(CurrentOrNewUserReport(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewSystemReport = { request ->
                    navController.navigate(SystemReport(requestData = Json.encodeToString(GetReportRequest.serializer(), request)))
                },
                viewAlternateIncidentReport = {
                    navController.navigate(AlternateIncident)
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

        composable<WmrcResponseTime> { backStackEntry ->

            WmrcResponseTimeScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<UserListReport> { backStackEntry ->

            UsersListScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<ReviewsByCongregation> { backStackEntry ->

            ReviewsByCongregationScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<ProcessedIncidents> { backStackEntry ->

            ProcessedIncidentsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<CurrentOrNewUserReport> { backStackEntry ->

            CurrentOrNewUserReportScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<SystemReport> { backStackEntry ->

            SystemReportScreen(
                onBackClick = { navController.popBackStack() }
            )
        }


        composable<AlternateIncident> { backStackEntry ->

            AlternateIncidentScreen(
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