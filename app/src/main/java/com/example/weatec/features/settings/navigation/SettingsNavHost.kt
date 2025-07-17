package com.example.weatec.features.settings.navigation

import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.R
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.features.apps.navigation.EditApp
import com.example.weatec.features.settings.presentation.CommonDataViewModel
import com.example.weatec.features.settings.presentation.setting_details.SettingDetailsScreen
import com.example.weatec.features.settings.presentation.settings_list.SettingsListScreen
import com.example.weatec.features.settings.presentation.settings_list.SettingsListViewModel
import com.example.weatec.features.settings.presentation.settings_list_filters.SettingsListFiltersScreen


fun NavGraphBuilder.settingsNavGraph(
    navController: NavHostController
) {

    navigation<SettingsGraph>(startDestination = SettingsList) {

        composable<SettingsList> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(SettingsGraph)
            }
            val viewModel: SettingsListViewModel = hiltViewModel(parentEntry)
            val context = LocalContext.current

            SettingsListScreen(viewModel, onFilterClick = {
                navController.navigate(SettingsFilter)
            }, onSettingClick = {
                if (PermissionsManager.canViewModule(Module.SystemSettings.View)) {
                    navController.navigate(
                        SettingDetails(
                            it.id ?: 0,
                            R.string.system_setting
                        )
                    )
                } else {
                    Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                        .show()
                }
            })
        }

        dialog<SettingsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(SettingsGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            val viewModel: SettingsListViewModel = hiltViewModel(parentEntry)

            SettingsListFiltersScreen(
                viewModel = commonDataViewModel,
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

        composable<SettingDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<SettingDetails>()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(SettingsGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            SettingDetailsScreen(
                commonDataViewModel = commonDataViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                settingTitle = stringResource(args.settingTitle)
            )
        }
    }
}