package com.example.weatec.features.usage_record.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen
import com.example.weatec.features.usage_record.presentation.usage_record_list_screen.UsageRecordListScreen
import com.example.weatec.features.usage_record.presentation.usage_record_list_screen.UsageRecordListViewModel
import com.example.weatec.features.users.presentation.UsersListScreen.UsersListViewModel

fun NavGraphBuilder.usageRecordNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {

    navigation<UsageRecordGraph>(startDestination = UsageRecordListScreen) {

        composable<UsageRecordListScreen> { backStackEntry ->

            UsageRecordListScreen(onFilterClick = {
                navController.navigate(UsageRecordFilterScreen)
            })
        }

        dialog<UsageRecordFilterScreen>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UsageRecordListScreen)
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