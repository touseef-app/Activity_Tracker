package com.example.weatec.features.incidents.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.presentation.event_logs_screen.EventLogsScreen
import com.example.weatec.features.incidents.presentation.incident_comments_screen.IncidentCommentsScreen
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsScreen
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsViewModel
import com.example.weatec.features.incidents.presentation.incident_list_filters.IncidentListFiltersScreen
import com.example.weatec.features.incidents.presentation.incident_logs_screen.IncidentLogsScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListViewModel
import com.example.weatec.features.usage_record.navigation.UsageRecordDetails
import com.example.weatec.features.users.navigation.UsersList

fun NavGraphBuilder.incidentsTabNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentsList) {

        composable<IncidentsList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(IncidentsList)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)

            IncidentsListScreen(viewModel, onFilterClick = {
                navController.navigate(IncidentsFilter)
            }, onIncidentClick = { obj ->
//                rootController.navigate(IncidentDetailsScreen(incident = Json.encodeToString(obj)))
                rootController.navigate(IncidentDetails)
            })
        }

        dialog<IncidentsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(IncidentsList)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)

            IncidentListFiltersScreen(viewModel.selectedFilters.value, onActionClick = { filters ->
                viewModel.updateFilters(filters)
                navController.popBackStack()
            }, onCloseClick = {
                navController.popBackStack()
            })
        }

    }
}

fun NavGraphBuilder.incidentsNavGraph(
    navController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentDetails) {

        composable<IncidentDetails> { backStackEntry ->
            val obj: IncidentDetails = backStackEntry.toRoute()
            val incident = Incident()//Json.decodeFromString<Incident>(obj.incident)
            IncidentDetailsScreen(viewModel = IncidentDetailsViewModel(incident), onBackClick = {
                navController.popBackStack()
            }, onIncidentLogsClick = {
                navController.navigate(IncidentLogs)
            }, onIncidentCommentsClick = {
                navController.navigate(IncidentComments(false))
            }, onEventLogsClick = {
                navController.navigate(EventLogs)
            }, onEventClick = {
                navController.navigate(UsageRecordDetails(123))
            })
        }

        composable<IncidentLogs> { backStackEntry ->
            IncidentLogsScreen(
                onBackClick = {
                    navController.popBackStack()
                })
        }

        composable<IncidentComments> { backStackEntry ->
            val args = backStackEntry.toRoute<IncidentComments>()

            IncidentCommentsScreen(
                openedFromDashboard = args.openedFromDashboard,
                onBackClick = {
                    navController.popBackStack()
                })
        }

        composable<EventLogs> { backStackEntry ->
            EventLogsScreen(
                onBackClick = {
                    navController.popBackStack()
                })
        }
    }
}