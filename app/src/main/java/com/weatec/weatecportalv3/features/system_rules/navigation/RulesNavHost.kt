package com.weatec.weatecportalv3.features.system_rules.navigation


import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.apps.navigation.EditApp

import com.weatec.weatecportalv3.features.categories.navigation.CategoriesList
import com.weatec.weatecportalv3.features.system_rules.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.features.system_rules.presentation.check_rules.CheckRulesScreen
import com.weatec.weatecportalv3.features.system_rules.presentation.check_rules.CheckRulesViewModel
import com.weatec.weatecportalv3.features.system_rules.presentation.edit_rule_screen.EditRuleScreen
import com.weatec.weatecportalv3.features.system_rules.presentation.rules_list_filters.RulesListFiltersScreen
import com.weatec.weatecportalv3.features.system_rules.presentation.rules_list_screen.RulesListScreen
import com.weatec.weatecportalv3.features.system_rules.presentation.rules_list_screen.RulesListViewModel

fun NavGraphBuilder.rulesNavGraph(
    navController: NavHostController
) {

    navigation<RulesGraph>(startDestination = RulesList) {

        composable<RulesList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RulesGraph)
            }
            val viewModel: RulesListViewModel = hiltViewModel(parentEntry)

            RulesListScreen(viewModel = viewModel, onFilterClick = {
                navController.navigate(RulesFilter)
            }, onAddClick = {
                navController.navigate(EditRuleDetails(null, true))
            }, onCheckRulesClick = {
                navController.navigate(CheckRules)
            }, onRuleClick = {
                if (PermissionsManager.canViewModule(Module.Contacts.View)) {
                    navController.navigate(EditRuleDetails(it.pointsRuleId))
                } else {
                    AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                        .show()
                }
            })
        }

        dialog<RulesFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RulesGraph)
            }
            val viewModel: RulesListViewModel = hiltViewModel(parentEntry)
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)

            RulesListFiltersScreen(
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

        composable<EditRuleDetails> { backStackEntry ->
            val params: EditRuleDetails = backStackEntry.toRoute()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RulesGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            val viewModel: RulesListViewModel = hiltViewModel(parentEntry)

            EditRuleScreen(commonDataViewModel = commonDataViewModel,
                isAdding = params.isAdding, onBackClick = {
                navController.popBackStack()
            }, onRuleDelete = {}, onRuleUpdate = {
                viewModel.presetFilters()
                navController.popBackStack()
            }, onAllCategoryDetails = {
                navController.navigate(
                    CategoriesList
                ) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        }

        composable<CheckRules> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RulesGraph)
            }
            val viewModel: CheckRulesViewModel = hiltViewModel(parentEntry)

            CheckRulesScreen(
                viewModel = viewModel,
                onRuleClick = {
                    if (PermissionsManager.canViewModule(Module.Contacts.View)) {
                        navController.navigate(EditRuleDetails(it))
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

    }

}