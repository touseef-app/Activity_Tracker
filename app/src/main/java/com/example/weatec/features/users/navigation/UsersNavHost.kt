package com.example.weatec.features.dashboard.navigation

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.incidents.presentation.UsersListScreen
import com.example.weatec.features.users.presentation.UsersFilterScreen.UsersFilterScreen
import com.example.weatec.features.users.presentation.UsersListScreen.UsersListViewModel

fun NavGraphBuilder.usersNavGraph(
    scrollStates:  MutableMap<String, LazyListState>,
    rootController: NavHostController,
    navController: NavHostController
) {

    navigation<UsersGraph>(startDestination = UsersListScreen) {

        composable<UsersListScreen> { backStackEntry ->

            val scrollStateTab = scrollStates.getOrPut(UsersGraph.toString()) { rememberLazyListState() }
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UsersListScreen)
            }
            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)

            UsersListScreen(
                viewModel,
                scrollState = scrollStateTab,
                onFilterClick = {
                    navController.navigate(UsersFilterScreen)
                }
            )
        }

        dialog<UsersFilterScreen>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UsersListScreen)
            }
            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)

            UsersFilterScreen(
                viewModel.selectedFilters.value,
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                }
            )
        }
    }

}