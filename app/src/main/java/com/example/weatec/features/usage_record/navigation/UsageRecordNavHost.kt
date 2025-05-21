package com.example.weatec.features.usage_record.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.users.navigation.EditUser
import com.example.weatec.features.devices.navigation.DeviceDetails
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsScreen
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen.UsageRecordFilterScreen
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen.UsageRecordFilterViewModel
import com.example.weatec.features.usage_record.presentation.usage_record_details_screen.UsageRecordDetailsScreen
import com.example.weatec.features.usage_record.presentation.usage_record_list_screen.UsageRecordListScreen
import com.example.weatec.features.usage_record.presentation.usage_record_list_screen.UsageRecordListViewModel
import com.example.weatec.navigation.TabsNav
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun NavGraphBuilder.usageRecordTabNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<UsageRecordGraph>(startDestination = UsageRecordList) {

        composable<UsageRecordList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: UsageRecordListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: UsageRecordFilterViewModel = hiltViewModel(parentEntry)

            UsageRecordListScreen(
                viewModel = viewModel,
                filtersViewModel = filterViewModel,
                onFilterClick = {
                    navController.navigate(UsageRecordFilter)
                }, onRecordClick = { obj ->
                    rootController.navigate(UsageRecordDetails(record = Json.encodeToString(obj)))
                })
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
                navController.navigate(DeviceDetails(id = 3))
            }, onGoToUserClick = {
                navController.navigate(EditUser)
            })
        }
    }
}