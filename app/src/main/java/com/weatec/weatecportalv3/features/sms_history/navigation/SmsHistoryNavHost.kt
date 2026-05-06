package com.weatec.weatecportalv3.features.sms_history.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.weatec.weatecportalv3.features.sms_history.presentation.rules_list_filters.SmsHistoryFiltersScreen
import com.weatec.weatecportalv3.features.sms_history.presentation.rules_list_screen.SmsHistoryListScreen
import com.weatec.weatecportalv3.features.sms_history.presentation.rules_list_screen.SmsHistoryViewModel
import com.weatec.weatecportalv3.features.system_rules.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.features.system_rules.presentation.rules_list_screen.RulesListViewModel

fun NavGraphBuilder.smsHistoryNavGraph(
    navController: NavHostController
) {

    navigation<SmsHistoryGraph>(startDestination = SmsHistoryList) {

        composable<SmsHistoryList> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(SmsHistoryGraph)
            }
            val viewModel: SmsHistoryViewModel = hiltViewModel(parentEntry)

            SmsHistoryListScreen(
                viewModel = viewModel,
                onFilterClick = {
                    navController.navigate(SmsHistoryFilters)
                }
            )
        }

        dialog<SmsHistoryFilters>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(SmsHistoryGraph)
            }
            val viewModel: SmsHistoryViewModel = hiltViewModel(parentEntry)
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)

            SmsHistoryFiltersScreen(
                commonDataViewModel = commonDataViewModel,
                filters = viewModel.selectedFilters.value,
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

    }

}