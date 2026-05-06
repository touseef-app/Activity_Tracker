package com.weatec.weatecportalv3.features.reports.navigation


import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.apps.navigation.EditApp
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.AppCommonDataViewModel
import com.weatec.weatecportalv3.features.device_high_scoring.navigation.DevicesHighScoring
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.presentation.alternate_incident_notification.AlternateIncidentScreen
import com.weatec.weatecportalv3.features.reports.presentation.app_list_report.AppListReportScreen
import com.weatec.weatecportalv3.features.reports.presentation.comment_request_report.CommentRequestScreen
import com.weatec.weatecportalv3.features.reports.presentation.current_user_report.CurrentOrNewUserReportScreen
import com.weatec.weatecportalv3.features.reports.presentation.incident_analysis_report.IncidentAnalysisScreen
import com.weatec.weatecportalv3.features.reports.presentation.incident_count_wmrc_group_report.IncidentCountWmrcGroupScreen
import com.weatec.weatecportalv3.features.reports.presentation.open_incidents_per_wmrc_report.OpenIncidentsPerWmrcScreen
import com.weatec.weatecportalv3.features.reports.presentation.processed_incidents.ProcessedIncidentsScreen
import com.weatec.weatecportalv3.features.reports.presentation.reports_list_screen.ReportsListScreen
import com.weatec.weatecportalv3.features.reports.presentation.reviews_by_congregation.ReviewsByCongregationScreen
import com.weatec.weatecportalv3.features.reports.presentation.score_adjustment_analysis.ScoreAdjAnalysisScreen
import com.weatec.weatecportalv3.features.reports.presentation.specific_app_user_report.SpecificAppUserReportScreen
import com.weatec.weatecportalv3.features.reports.presentation.system_report.SystemReportScreen
import com.weatec.weatecportalv3.features.reports.presentation.urls_vs_incidents_report.UrlsVsIncidentsScreen
import com.weatec.weatecportalv3.features.reports.presentation.users_list.UsersListScreen
import com.weatec.weatecportalv3.features.reports.presentation.wmrc_average_response_time_report.WmrcAverageResponseTimeScreen
import com.weatec.weatecportalv3.features.reports.presentation.wmrc_time_report.WmrcResponseTimeScreen
import kotlinx.serialization.json.Json

fun NavGraphBuilder.reportsNavGraph(
    navController: NavHostController
) {

    navigation<ReportsGraph>(startDestination = ReportTypesList) {

        composable<ReportTypesList> { backStackEntry ->

            ReportsListScreen(
                viewIncidentReport = { request ->
                    navController.navigate(
                        IncidentAnalysis(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewUrlsVsIncidentsReport = { request ->
                    navController.navigate(
                        UrlsVsIncidentsReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewScoreAdjReport = { request ->
                    navController.navigate(
                        ScoreAdjustmentAnalysis(
                            requestData = Json.encodeToString(
                                DetailedReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewWmrcResponseTimeReport = { request ->
                    navController.navigate(
                        WmrcResponseTime(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewUsersList = { request ->
                    navController.navigate(
                        UserListReport(
                            requestData = Json.encodeToString(
                                DetailedReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewReviewsByCongregation = { request ->
                    navController.navigate(
                        ReviewsByCongregation(
                            requestData = Json.encodeToString(
                                DetailedReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewProcessedIncidents = { request ->
                    navController.navigate(
                        ProcessedIncidents(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewCurrentUserReport = { request ->
                    navController.navigate(
                        CurrentOrNewUserReport(
                            requestData = Json.encodeToString(
                                DetailedReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewNewUserReport = { request ->
                    navController.navigate(
                        CurrentOrNewUserReport(
                            requestData = Json.encodeToString(
                                DetailedReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewSystemReport = { request ->
                    navController.navigate(
                        SystemReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewAlternateIncidentReport = {
                    navController.navigate(AlternateIncident)
                },
                viewSpecificAppUserReport = { request ->
                    navController.navigate(
                        SpecificAppUserReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewAppListReport = { request ->
                    navController.navigate(
                        AppListReport(
                            requestData = Json.encodeToString(
                                DetailedReportRequest.serializer(),
                                request
                            )
                        )
                    )
                }
                , viewWmrcAvgResponseTimeReport = { request ->
                    navController.navigate(
                        WmrcAverageResponseTimeReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewCommentRequestReport = { request ->
                    navController.navigate(
                        CommentRequestReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewOpenIncPerWmrcReport = { request ->
                    navController.navigate(
                        OpenIncPerWmrcReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewIncidentCountReport = { request ->
                    navController.navigate(
                        IncidentCountWmrcGroupReport(
                            requestData = Json.encodeToString(
                                BasicReportRequest.serializer(),
                                request
                            )
                        )
                    )
                },
                viewDevicesHighScoringReport = { request ->
                    navController.navigate(
                        DevicesHighScoring(request)
                    )
                },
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
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ReportsGraph)
            }
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)
            AppListReportScreen(
                appCommonDataViewModel = appCommonDataViewModel,
                onBackClick = { navController.popBackStack() },
                onAppClick = {
                    if (PermissionsManager.canViewModule(Module.Apps.View)) {
                        appCommonDataViewModel.getUsersForFilters()
                        if (it.categorization?.otherDevice?.categoryName == "NewApp" || it.categorization?.otherDevice?.categoryId == 163) {
                            navController.navigate(EditApp(it.id ?: 0, isUnCategorizedApp = true))
                        } else {
                            navController.navigate(EditApp(it.id ?: 0))
                        }
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
            )
        }

        composable<UrlsVsIncidentsReport> { backStackEntry ->
            UrlsVsIncidentsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<WmrcAverageResponseTimeReport> { backStackEntry ->

            WmrcAverageResponseTimeScreen (
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<CommentRequestReport> { backStackEntry ->

            CommentRequestScreen (
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<OpenIncPerWmrcReport> { backStackEntry ->

            OpenIncidentsPerWmrcScreen (
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<IncidentCountWmrcGroupReport> { backStackEntry ->

            IncidentCountWmrcGroupScreen (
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