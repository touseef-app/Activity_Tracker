package com.example.weatec.features.reports.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.reports.data.api.DetailedReportRequest
import com.example.weatec.features.reports.presentation.alternate_incident_notification.AlternateIncidentScreen
import com.example.weatec.features.reports.presentation.app_list_report.AppListReportScreen
import com.example.weatec.features.reports.presentation.current_user_report.CurrentOrNewUserReportScreen
import com.example.weatec.features.reports.presentation.incident_analysis_report.IncidentAnalysisScreen
import com.example.weatec.features.reports.presentation.processed_incidents.ProcessedIncidentsScreen
import com.example.weatec.features.reports.presentation.reports_list_screen.ReportsListScreen
import com.example.weatec.features.reports.presentation.reviews_by_congregation.ReviewsByCongregationScreen
import com.example.weatec.features.reports.presentation.score_adjustment_analysis.ScoreAdjAnalysisScreen
import com.example.weatec.features.reports.presentation.specific_app_user_report.SpecificAppUserReportScreen
import com.example.weatec.features.reports.presentation.system_report.SystemReportScreen
import com.example.weatec.features.reports.presentation.urls_vs_incidents_report.UrlsVsIncidentsScreen
import com.example.weatec.features.reports.presentation.users_list.UsersListScreen
import com.example.weatec.features.reports.presentation.wmrc_time_report.WmrcResponseTimeScreen
import kotlinx.serialization.json.Json

fun NavGraphBuilder.reportsNavGraph(
    navController: NavHostController
) {

    navigation<ReportsGraph>(startDestination = ReportTypesList) {

        composable<ReportTypesList> { backStackEntry ->

            ReportsListScreen(
                viewIncidentReport = { request ->
                    navController.navigate(IncidentAnalysis(requestData = Json.encodeToString(BasicReportRequest.serializer(), request)))
                },
                viewUrlsVsIncidentsReport = { request ->
                    navController.navigate(UrlsVsIncidentsReport(requestData = Json.encodeToString(BasicReportRequest.serializer(), request)))
                },
                viewScoreAdjReport = { request ->
                    navController.navigate(ScoreAdjustmentAnalysis(requestData = Json.encodeToString(DetailedReportRequest.serializer(), request)))
                },
                viewWmrcResponseTimeReport = { request ->
                    navController.navigate(WmrcResponseTime(requestData = Json.encodeToString(BasicReportRequest.serializer(), request)))
                },
                viewUsersList = { request ->
                    navController.navigate(UserListReport(requestData = Json.encodeToString(DetailedReportRequest.serializer(), request)))
                },
                viewReviewsByCongregation = { request ->
                    navController.navigate(ReviewsByCongregation(requestData = Json.encodeToString(DetailedReportRequest.serializer(), request)))
                },
                viewProcessedIncidents = { request ->
                    navController.navigate(ProcessedIncidents(requestData = Json.encodeToString(BasicReportRequest.serializer(), request)))
                },
                viewCurrentUserReport = { request ->
                    navController.navigate(CurrentOrNewUserReport(requestData = Json.encodeToString(DetailedReportRequest.serializer(), request)))
                },
                viewNewUserReport = { request ->
                    navController.navigate(CurrentOrNewUserReport(requestData = Json.encodeToString(DetailedReportRequest.serializer(), request)))
                },
                viewSystemReport = { request ->
                    navController.navigate(SystemReport(requestData = Json.encodeToString(BasicReportRequest.serializer(), request)))
                },
                viewAlternateIncidentReport = {
                    navController.navigate(AlternateIncident)
                },
                viewSpecificAppUserReport = { request ->
                    navController.navigate(SpecificAppUserReport(requestData = Json.encodeToString(BasicReportRequest.serializer(), request)))
                },
                viewAppListReport = { request ->
                    navController.navigate(AppListReport(requestData = Json.encodeToString(DetailedReportRequest.serializer(), request)))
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

        composable<SpecificAppUserReport> { backStackEntry ->
            SpecificAppUserReportScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<AppListReport> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ReportsGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            AppListReportScreen(
                commonDataViewModel = commonDataViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<UrlsVsIncidentsReport> { backStackEntry ->
            UrlsVsIncidentsScreen(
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