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
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen
import com.example.weatec.features.usage_record.presentation.usage_record_details_screen.UsageRecordDetailsScreen
import com.example.weatec.features.usage_record.presentation.usage_record_list_screen.UsageRecordListScreen
import com.example.weatec.features.usage_record.presentation.usage_record_list_screen.UsageRecordListViewModel

fun NavGraphBuilder.usageRecordTabNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<UsageRecordGraph>(startDestination = UsageRecordList) {

        composable<UsageRecordList> { backStackEntry ->

            UsageRecordListScreen(onFilterClick = {
                navController.navigate(UsageRecordFilter)
            }, onRecordClick = {
                rootController.navigate(UsageRecordDetails)
            })
        }

        dialog<UsageRecordFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UsageRecordList)
            }
            val viewModel: UsageRecordListViewModel = hiltViewModel(parentEntry)

            UsageRecordFilterScreen(viewModel.selectedFilters.value, onActionClick = { filters ->
                viewModel.updateFilters(filters)
                navController.popBackStack()
            }, onCloseClick = {
                navController.popBackStack()
            })
        }
    }

}

fun NavGraphBuilder.usageRecordNavGraph(
    navController: NavHostController
) {
    navigation<UsageRecordGraph>(startDestination = UsageRecordDetails) {
        composable<UsageRecordDetails> { backStackEntry ->
            UsageRecordDetailsScreen(onBackClick = {
                navController.popBackStack()
            }, onGoToDeviceClick = {
                navController.navigate(DeviceDetails(id = "3"))
            }, onGoToUserClick = {
                navController.navigate(EditUser)
            })
        }
    }
}