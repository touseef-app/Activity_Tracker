package com.example.weatec.features.incidents.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.navigation.UsersFilterScreen
import com.example.weatec.features.dashboard.navigation.UsersListScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListScreen
import com.example.weatec.features.incidents.presentation.incidents_list.IncidentsListViewModel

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
//                navController.navigate(IncidentsFilterScreen)
            }, onIncidentClick = { user ->
//                navController.navigate(EditUserScreen)
            })
        }

//        dialog<IncidentsFilterScreen>(
//            dialogProperties = DialogProperties(
//                usePlatformDefaultWidth = false, dismissOnClickOutside = false
//            )
//        ) { backStackEntry ->
//
//            val parentEntry = remember(backStackEntry) {
//                navController.getBackStackEntry(UsersListScreen)
//            }
//            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)
//
//            UsersFilterScreen(viewModel.selectedFilters.value, onActionClick = { filters ->
//                viewModel.updateFilters(filters)
//                navController.popBackStack()
//            }, onCloseClick = {
//                navController.popBackStack()
//            })
//        }
    }
}