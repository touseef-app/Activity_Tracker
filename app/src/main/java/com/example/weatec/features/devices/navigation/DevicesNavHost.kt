package com.example.weatec.features.devices.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.dashboard.navigation.UsersListScreen
import com.example.weatec.features.devices.presentation.DevicesFilterScreen.DevicesFilterScreen
import com.example.weatec.features.devices.presentation.DevicesList.DevicesListScreen
import com.example.weatec.features.devices.presentation.DevicesList.DevicesListViewModel

fun NavGraphBuilder.devicesNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {
    navigation<DevicesGraph>(startDestination = DevicesListScreen) {

        composable<DevicesListScreen> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(DevicesListScreen)
            }
            val viewModel: DevicesListViewModel = hiltViewModel(parentEntry)

            DevicesListScreen(viewModel, onFilterClick = {
                navController.navigate(DevicesFilterScreen)
            })
        }

        dialog<DevicesFilterScreen>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(DevicesListScreen)
            }
            val viewModel: DevicesListViewModel = hiltViewModel(parentEntry)

            DevicesFilterScreen(viewModel.selectedFilters.value, onActionClick = { filters ->
                viewModel.updateFilters(filters)
                navController.popBackStack()
            }, onCloseClick = {
                navController.popBackStack()
            })
        }
    }

}