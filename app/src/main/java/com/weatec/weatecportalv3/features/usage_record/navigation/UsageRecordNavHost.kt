package com.weatec.weatecportalv3.features.usage_record.navigation


import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.users.navigation.EditUser
import com.weatec.weatecportalv3.features.devices.navigation.DeviceDetails
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentDetails
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters
import com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_filter_screen.UsageRecordFilterScreen
import com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_filter_screen.UsageRecordFilterViewModel
import com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_details_screen.UsageRecordDetailsScreen
import com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_list_screen.UsageRecordListScreen
import com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_list_screen.UsageRecordListViewModel
import com.weatec.weatecportalv3.navigation.TabsNav

fun NavGraphBuilder.usageRecordTabNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<UsageRecordGraph>(startDestination = UsageRecordList()) {

        composable<UsageRecordList> { backStackEntry ->
            val context = LocalContext.current
            if (!PermissionsManager.canViewModule(Module.UsageRecord.List)) {
                val drawerController = LocalDrawerController.current
                Column {
                    NavBar(
                        title = stringResource(R.string.usage_records),
                        leftIcon = painterResource(R.drawable.hamburger),
                        onLeftClick = { drawerController.open() })
                    NoAccessView()
                }
            } else {
                val args = backStackEntry.toRoute<UsageRecordList>()

                val parentEntry = remember(backStackEntry) {
                    rootController.getBackStackEntry(TabsNav)
                }
                val viewModel: UsageRecordListViewModel = hiltViewModel(parentEntry)
                val filterViewModel: UsageRecordFilterViewModel = hiltViewModel(parentEntry)

                LaunchedEffect(args.filterDeviceName) {
                    if (args.filterDeviceName != null) {
                        viewModel.updateFilters(
                            UsageRecordListFilters(
                                device = Device(
                                    deviceId = args.filterDeviceId,
                                    name = args.filterDeviceName
                                )
                            )
                        )
                    }
                }

                UsageRecordListScreen(
                    viewModel = viewModel,
                    filtersViewModel = filterViewModel,
                    onFilterClick = {
                        navController.navigate(UsageRecordFilter)
                    }, onRecordClick = { obj ->
                        if (PermissionsManager.canViewModule(Module.UsageRecord.View)) {
                            rootController.navigate(UsageRecordDetails(id = obj.eventId ?: 0))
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

        dialog<UsageRecordFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: UsageRecordListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: UsageRecordFilterViewModel = hiltViewModel(parentEntry)

            UsageRecordFilterScreen(
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value ?: UsageRecordListFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters(filterViewModel.filtersState.value.sourcesList)
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }
    }

}

fun NavGraphBuilder.usageRecordNavGraph(
    navController: NavHostController
) {
    navigation<UsageRecordGraph>(startDestination = UsageRecordDetails::class) {
        composable<UsageRecordDetails> { backStackEntry ->
            UsageRecordDetailsScreen(onBackClick = {
                navController.popBackStack()
            }, onGoToDeviceClick = {
                navController.popBackStack()
                navController.navigate(DeviceDetails(id = it))
            }, onGoToUserClick = {
                navController.navigate(EditUser(it.userId ?: 0))
            }, onGoToIncidentClick = {
                navController.navigate(
                    IncidentDetails(
                        id = it,
                        userId = AppState.currentUser.value?.userId,
                        fromDashboardComments = true
                    )
                )
            })
        }
    }
}