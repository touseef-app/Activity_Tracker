package com.example.weatec.features.devices.navigation

import android.R.attr.name
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.LocalActivity
import com.example.weatec.features.dashboard.navigation.DashboardGraph
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.navigation.DevicesList
import com.example.weatec.features.devices.presentation.device_details_screen.DeviceDetailsScreen
import com.example.weatec.features.devices.presentation.devices_filter_screen.DevicesFilterScreen
import com.example.weatec.features.devices.presentation.devices_filter_screen.DevicesFilterViewModel
import com.example.weatec.features.devices.presentation.devices_list.DevicesListScreen
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.features.usage_record.navigation.UsageRecordGraph
import com.example.weatec.features.usage_record.navigation.UsageRecordList
import com.example.weatec.navigation.TabsNav
import java.util.Map.entry

fun NavGraphBuilder.devicesTabNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {
    navigation<DevicesGraph>(startDestination = DevicesList) {

        composable<DevicesList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: DevicesListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: DevicesFilterViewModel = hiltViewModel(parentEntry)

            DevicesListScreen(
                viewModel = viewModel,
                filtersViewModel = filterViewModel,
                onFilterClick = {
                    navController.navigate(DevicesFilter)
                },
                onDeviceClick = { device ->
                    rootController.navigate(DeviceDetails(device.deviceId ?: -1))
                })
        }

        dialog<DevicesFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: DevicesListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: DevicesFilterViewModel = hiltViewModel(parentEntry)

            DevicesFilterScreen(
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value ?: DeviceListFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                }, onResetFiltersClick = {
                    viewModel.presetFilters(
                        filterViewModel.filtersState.value.sourcesList,
                        filterViewModel.filtersState.value.deviceAssignments
                    )
                    navController.popBackStack()
                }, onCloseClick = {
                    navController.popBackStack()
                })
        }
    }

}

fun NavGraphBuilder.devicesNavGraph(
    navController: NavHostController,
    tabsNavController: NavHostController
) {
    navigation<DevicesGraph>(startDestination = DeviceDetails::class) {
        composable<DeviceDetails> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(TabsNav)
            }
            val viewModel: DevicesListViewModel = hiltViewModel(parentEntry)

            DeviceDetailsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onDeleteDevice = { device ->
                    navController.popBackStack()
                    viewModel.deviceDeleted(device.deviceId ?: -1)
                },
                onGoToUsageClick = { device ->
                    navController.popBackStack()
                    tabsNavController.navigate(
                        UsageRecordList(
                            filterDeviceName = device.name,
                            filterDeviceId = device.deviceId
                        )
                    ) {
                        popUpTo(0) {
                            inclusive = false
                        }
                    }
                }
            )
        }
    }

}