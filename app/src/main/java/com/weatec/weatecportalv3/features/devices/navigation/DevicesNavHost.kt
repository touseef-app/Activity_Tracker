package com.weatec.weatecportalv3.features.devices.navigation


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.incidents.data.UserType
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.devices.data.DeviceListFilters
import com.weatec.weatecportalv3.features.devices.presentation.device_details_screen.DeviceDetailsScreen
import com.weatec.weatecportalv3.features.devices.presentation.devices_filter_screen.DevicesFilterScreen
import com.weatec.weatecportalv3.features.devices.presentation.devices_filter_screen.DevicesFilterViewModel
import com.weatec.weatecportalv3.features.devices.presentation.devices_list.DevicesListScreen
import com.weatec.weatecportalv3.features.devices.presentation.devices_list.DevicesListViewModel
import com.weatec.weatecportalv3.features.devices.presentation.user_devices.UserDevicesList
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.usage_record.navigation.UsageRecordList
import com.weatec.weatecportalv3.navigation.TabsNav

fun NavGraphBuilder.devicesTabNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {
    navigation<DevicesGraph>(startDestination = DevicesList) {

        composable<DevicesList> { backStackEntry ->
            val context = LocalContext.current
            if (!PermissionsManager.canViewModule(Module.Devices.List)) {
                val drawerController = LocalDrawerController.current
                if (AppState.currentUser.value?.role == UserType.USER.label) {
                    Column {
                        NavBar(
                            title = stringResource(R.string.my_devices),
                            leftIcon = painterResource(R.drawable.hamburger),
                            onLeftClick = { drawerController.open() })
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                        ) {
                            UserDevicesList(
                                userId = AppState.currentUser.value?.userId ?: -1,
                                onAddClick = null,
                                onEditDeviceClick = null,
                            )
                        }
                    }
                } else {
                    Column {
                        NavBar(
                            title = stringResource(R.string.devices),
                            leftIcon = painterResource(R.drawable.hamburger),
                            onLeftClick = { drawerController.open() })
                        NoAccessView()
                    }
                }
            } else {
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
                        if (PermissionsManager.canViewModule(Module.Devices.View)) {
                            rootController.navigate(DeviceDetails(device.deviceId ?: -1))
                        } else {
                            AppToast.makeText(
                                context,
                                R.string.access_denied_message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    })
            }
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
            val filterViewModel: DevicesFilterViewModel = hiltViewModel(parentEntry)

            DeviceDetailsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onDeviceDelete = { device ->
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
                },
                onDeviceUpdate = {
                    viewModel.presetFilters(
                        filterViewModel.filtersState.value.sourcesList,
                        filterViewModel.filtersState.value.deviceAssignments
                    )
                    navController.popBackStack()
                }
            )
        }
    }

}