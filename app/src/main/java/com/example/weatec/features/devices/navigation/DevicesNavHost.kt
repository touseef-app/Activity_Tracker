package com.example.weatec.features.devices.navigation

import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.LocalActivity
import com.example.weatec.features.devices.presentation.device_details_screen.DeviceDetailsScreen
import com.example.weatec.features.devices.presentation.devices_filter_screen.DevicesFilterScreen
import com.example.weatec.features.devices.presentation.devices_list.DevicesListScreen
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel

fun NavGraphBuilder.devicesTabNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {
    navigation<DevicesGraph>(startDestination = DevicesList) {

        composable<DevicesList> { backStackEntry ->

//            val parentEntry = remember(backStackEntry) {
//                navController.getBackStackEntry(DevicesListScreen)
//            }
            val viewModel: DevicesListViewModel = hiltViewModel(LocalActivity.current)

            DevicesListScreen(viewModel, onFilterClick = {
                navController.navigate(DevicesFilter)
            }, onDeviceClick = { device ->
                rootController.navigate(DeviceDetails)
            })
        }

        dialog<DevicesFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val viewModel: DevicesListViewModel = hiltViewModel(LocalActivity.current)

            DevicesFilterScreen(
                filters = viewModel.selectedFilters.value,
                deviceSources = viewModel.deviceSources.value,
                devicePlatforms = viewModel.devicePlatforms.value,
                deviceAssignments = viewModel.deviceAssignments,
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                }, onCloseClick = {
                    navController.popBackStack()
                })
        }
    }

}

fun NavGraphBuilder.devicesNavGraph(
    navController: NavHostController
) {
    navigation<DevicesGraph>(startDestination = DeviceDetails) {
        composable<DeviceDetails> { backStackEntry ->
            DeviceDetailsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }

}