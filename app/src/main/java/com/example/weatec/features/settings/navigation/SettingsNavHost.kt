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
import com.example.weatec.features.contacts.navigation.ContactsGraph
import com.example.weatec.features.contacts.presentation.contacts_list_screen.ContactsListViewModel
import com.example.weatec.features.settings.presentation.ref_category_levels.edit_ref_category_level.EditRefCategoryLevelScreen
import com.example.weatec.features.settings.presentation.ref_category_levels.ref_category_levels_list.RefCategoryLevelsListScreen
import com.example.weatec.features.settings.presentation.ref_category_levels.ref_category_levels_list.RefCategoryLevelsListViewModel
import com.example.weatec.features.settings.presentation.system_settings.CommonDataViewModel
import com.example.weatec.features.settings.presentation.ref_levels.ref_levels_list.RefLevelsListScreen
import com.example.weatec.features.settings.presentation.system_settings.edit_setting.EditSettingScreen
import com.example.weatec.features.settings.presentation.ref_levels.edit_ref_level.EditRefLevelScreen
import com.example.weatec.features.settings.presentation.ref_levels.ref_levels_list.RefLevelsListViewModel
import com.example.weatec.features.settings.presentation.score_adjustment_reasons.adjustment_reasons_list.ScoreAdjustmentReasonsListScreen
import com.example.weatec.features.settings.presentation.score_adjustment_reasons.adjustment_reasons_list.ScoreAdjustmentReasonsListViewModel
import com.example.weatec.features.settings.presentation.score_adjustment_reasons.edit_score_adjustment_reason.EditScoreAdjustmentReasonScreen
import com.example.weatec.features.settings.presentation.system_settings.settings_list.SettingsListScreen
import com.example.weatec.features.settings.presentation.system_settings.settings_list.SettingsListViewModel
import com.example.weatec.features.settings.presentation.system_settings.settings_list_filters.SettingsListFiltersScreen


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
                        EditSettingDetails(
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

        composable<EditSettingDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<EditSettingDetails>()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(SettingsGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            EditSettingScreen(
                commonDataViewModel = commonDataViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                settingTitle = stringResource(args.settingTitle)
            )
        }

        composable<RefLevelsList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RefLevelsList)
            }
            val viewModel: RefLevelsListViewModel = hiltViewModel(parentEntry)
            RefLevelsListScreen(
                viewModel = viewModel,
                onItemClick = {
                    if (PermissionsManager.canViewModule(Module.RefLevels.View)) {
                        navController.navigate(
                            EditRefLevelDetails(
                                it.levelCd ?: ""
                            )
                        )
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            )
        }

        composable<EditRefLevelDetails> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RefLevelsList)
            }
            val viewModel: RefLevelsListViewModel = hiltViewModel(parentEntry)
            EditRefLevelScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onUpdate = {
                    viewModel.getList()
                }
            )
        }

        composable<RefCategoryLevelsList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RefCategoryLevelsList)
            }
            val viewModel: RefCategoryLevelsListViewModel = hiltViewModel(parentEntry)
            RefCategoryLevelsListScreen(
                viewModel = viewModel,
                onItemClick = {
                    if (PermissionsManager.canViewModule(Module.RefCategoryLevels.View)) {
                        navController.navigate(
                            EditRefCategoryLevelDetails(
                                it.categoryLevelCD ?: ""
                            )
                        )
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            )
        }

        composable<EditRefCategoryLevelDetails> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RefCategoryLevelsList)
            }
            val viewModel: RefCategoryLevelsListViewModel = hiltViewModel(parentEntry)
            EditRefCategoryLevelScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onUpdate = {
                    viewModel.getList()
                }
            )
        }

        composable<ScoreAdjustmentReasonsList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ScoreAdjustmentReasonsList)
            }
            val viewModel: ScoreAdjustmentReasonsListViewModel = hiltViewModel(parentEntry)
            ScoreAdjustmentReasonsListScreen(
                viewModel = viewModel,
                onItemClick = {
                    if (PermissionsManager.canViewModule(Module.ScoreAdjustmentReasons.View)) {
                        navController.navigate(
                            EditScoreAdjustmentReason(
                                it.reasonId ?: 0
                            )
                        )
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            )
        }

        composable<EditScoreAdjustmentReason> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ScoreAdjustmentReasonsList)
            }
            val viewModel: ScoreAdjustmentReasonsListViewModel = hiltViewModel(parentEntry)
            EditScoreAdjustmentReasonScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onReasonUpdate = {
                    viewModel.getList()
                },
                onReasonDelete = {
                    navController.popBackStack()
                    viewModel.getList()
                }
            )
        }
    }
}