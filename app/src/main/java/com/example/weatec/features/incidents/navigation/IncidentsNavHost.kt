package com.example.weatec.features.incidents.navigation

import android.os.Bundle
import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.dashboard.navigation.AssignContactScreen
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.presentation.event_logs_screen.EventLogsScreen
import com.example.weatec.features.incidents.presentation.incident_comments_screen.IncidentCommentsScreen
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsScreen
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsViewModel
import com.example.weatec.features.incidents.presentation.incident_list_filters.IncidentListFiltersScreen
import com.example.weatec.features.incidents.presentation.incident_logs_screen.IncidentLogsScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListViewModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun NavGraphBuilder.incidentsNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentsListScreen) {

        composable<IncidentsListScreen> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(IncidentsListScreen)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)

            IncidentsListScreen(viewModel, onFilterClick = {
                navController.navigate(IncidentsFilterScreen)
            }, onIncidentClick = { obj ->
                navController.navigate(IncidentDetailsScreen(incident = Json.encodeToString(obj)))
            })
        }

        dialog<IncidentsFilterScreen>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(IncidentsListScreen)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)

            IncidentListFiltersScreen(viewModel.selectedFilters.value, onActionClick = { filters ->
                viewModel.updateFilters(filters)
                navController.popBackStack()
            }, onCloseClick = {
                navController.popBackStack()
            })
        }

        composable<IncidentDetailsScreen> { backStackEntry ->
            val obj: IncidentDetailsScreen = backStackEntry.toRoute()
            val incident = Json.decodeFromString<Incident>(obj.incident)
            IncidentDetailsScreen(
                viewModel = IncidentDetailsViewModel(incident),
                 onBackClick = {
                    navController.popBackStack()
                },
                onIncidentLogsClick = {
                    navController.navigate(IncidentLogsScreen)
                },
                onIncidentCommentsClick = {
                    navController.navigate(IncidentCommentsScreen)
                },
                onEventLogsClick = {
                    navController.navigate(EventLogsScreen)
                }
            )
        }

        composable<IncidentLogsScreen> { backStackEntry ->
            IncidentLogsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<IncidentCommentsScreen> { backStackEntry ->
            IncidentCommentsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<EventLogsScreen> { backStackEntry ->
            EventLogsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}