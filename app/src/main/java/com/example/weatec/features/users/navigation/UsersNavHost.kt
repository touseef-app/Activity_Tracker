package com.example.weatec.features.dashboard.navigation

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.example.weatec.features.users.presentation.AddUserScreen.AddUserScreen
import com.example.weatec.features.users.presentation.UsersFilterScreen.UsersFilterScreen
import com.example.weatec.features.users.presentation.UsersListScreen.UsersListScreen
import com.example.weatec.features.users.presentation.UsersListScreen.UsersListViewModel

fun NavGraphBuilder.usersNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {

    navigation<UsersGraph>(startDestination = UsersListScreen) {

        composable<UsersListScreen> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UsersListScreen)
            }
            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)

            UsersListScreen(viewModel, onFilterClick = {
                navController.navigate(UsersFilterScreen)
            }, onAddClick = {
                navController.navigate(AddUserScreen)
            })
        }

        dialog<UsersFilterScreen>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UsersListScreen)
            }
            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)

            UsersFilterScreen(viewModel.selectedFilters.value, onActionClick = { filters ->
                viewModel.updateFilters(filters)
                navController.popBackStack()
            }, onCloseClick = {
                navController.popBackStack()
            })
        }

        composable<AddUserScreen> { backStackEntry ->
            AddUserScreen(
                onBackClick = {
                    navController.popBackStack()
                })
        }
    }

}