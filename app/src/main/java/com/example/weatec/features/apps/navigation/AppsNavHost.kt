package com.example.weatec.features.apps.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.apps.presentation.app_groups_list.AppGroupsListScreen
import com.example.weatec.features.apps.presentation.app_groups_list.AppGroupsListViewModel
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppGroupsFilterScreen
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppsFilterScreen
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppsFilterViewModel
import com.example.weatec.features.apps.presentation.apps_list_screen.AppsListScreen
import com.example.weatec.features.apps.presentation.apps_list_screen.AppsListViewModel
import com.example.weatec.features.apps.presentation.edit_app_screen.EditAppScreen
import com.example.weatec.features.apps.presentation.edit_app_screen.EditAppViewModel
import com.example.weatec.features.contacts.navigation.ContactDetails
import com.example.weatec.features.contacts.navigation.NewContact

fun NavGraphBuilder.appsNavGraph(
    navController: NavHostController
) {

    navigation<AppsGraph>(startDestination = AppsList) {

        composable<AppsList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)

            AppsListScreen(viewModel = viewModel, onFilterClick = {
                navController.navigate(AppsFilter)
            }, onAddClick = {
                navController.navigate(NewContact)
            }, onAppGroupsClick = {
                navController.navigate(AppGroups)
            }, onAppClick = {
                navController.navigate(EditApp(it.id ?: 0))
            })
        }

        dialog<AppsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: AppsFilterViewModel = hiltViewModel(parentEntry)

            AppsFilterScreen(
                viewModel = filterViewModel,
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

        composable<AppGroups> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppGroups)
            }
            val viewModel: AppGroupsListViewModel = hiltViewModel(parentEntry)

            AppGroupsListScreen(viewModel = viewModel, onFilterClick = {
                navController.navigate(AppGroupsFilter)
            }, onBackClick = {
                navController.popBackStack()
            })
        }

        dialog<AppGroupsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppGroups)
            }
            val viewModel: AppGroupsListViewModel = hiltViewModel(parentEntry)

            AppGroupsFilterScreen(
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

        composable<EditApp> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(EditApp)
            }
            val viewModel: EditAppViewModel = hiltViewModel(parentEntry)

            EditAppScreen(viewModel = viewModel, onBackClick = {
                navController.popBackStack()
            })
        }

    }

}