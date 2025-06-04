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
import com.example.weatec.features.incidents.data.IncidentListFilters
import com.example.weatec.features.incidents.presentation.incident_comments_screen.IncidentCommentsScreen
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsScreen
import com.example.weatec.features.incidents.presentation.incident_list_filters.IncidentListFilterViewModel
import com.example.weatec.features.incidents.presentation.incident_list_filters.IncidentListFiltersScreen
import com.example.weatec.features.incidents.presentation.incident_logs_screen.IncidentLogsScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListViewModel
import com.example.weatec.navigation.TabsNav

fun NavGraphBuilder.incidentsTabNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentsList) {

        composable<IncidentsList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            IncidentsListScreen(viewModel, filterViewModel, onFilterClick = {
                navController.navigate(IncidentsFilter)
            }, onIncidentClick = { obj ->
                rootController.navigate(IncidentDetails(id = obj.incidentId ?: 0))
            })
        }

        dialog<IncidentsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            IncidentListFiltersScreen(
                filterViewModel,
                viewModel.selectedFilters.value ?: IncidentListFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters(filterViewModel.filtersState.value.statusesList)
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

    }
}

fun NavGraphBuilder.incidentsNavGraph(
    navController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentDetails::class) {

        composable<IncidentDetails> { backStackEntry ->
            IncidentDetailsScreen(onBackClick = {
                navController.popBackStack()
            }, onIncidentLogsClick = {
                navController.navigate(IncidentLogs)
            }
            )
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
                openedFromDashboard = args.openedFromDashboard, onBackClick = {
                    navController.popBackStack()
                })
        }
    }
}