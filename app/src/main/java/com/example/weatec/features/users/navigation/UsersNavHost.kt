package com.example.weatec.features.users.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.devices.navigation.AddDeviceToUserScreen
import com.example.weatec.features.dashboard.navigation.AddUserScreen
import com.example.weatec.features.dashboard.navigation.AssignContactScreen
import com.example.weatec.features.dashboard.navigation.EditUserScreen
import com.example.weatec.features.dashboard.navigation.NewContactScreen
import com.example.weatec.features.dashboard.navigation.UsersFilterScreen
import com.example.weatec.features.dashboard.navigation.UsersGraph
import com.example.weatec.features.dashboard.navigation.UsersListScreen
import com.example.weatec.features.devices.presentation.AddDeviceToUser.AddDeviceToUserScreen
import com.example.weatec.features.users.presentation.AddUserScreen.AddUserScreen
import com.example.weatec.features.users.presentation.AssignContactScreen.AssignContactScreen
import com.example.weatec.features.users.presentation.EditUserScreen.EditUserScreen
import com.example.weatec.features.users.presentation.NewContactScreen.NewContactScreen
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
            }/*, onUserClick = { user ->
                navController.navigate(EditUserScreen)
            }*/)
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
                },
                onAssignContactClick = { label ->
                    navController.navigate(
                        AssignContactScreen(
                            contactLabel = label
                        )
                    )
                }
            )
        }

        composable<AssignContactScreen> { backStackEntry ->
            val obj: AssignContactScreen = backStackEntry.toRoute()
            AssignContactScreen(
                contactLabel = obj.contactLabel,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddNewClick = {
                    navController.navigate(NewContactScreen)
                }
            )
        }

        composable<NewContactScreen> { backStackEntry ->
            NewContactScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<EditUserScreen> { backStackEntry ->
            EditUserScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddDeviceToUserClick = {
                    navController.navigate(AddDeviceToUserScreen)
                }
            )
        }

        dialog<AddDeviceToUserScreen>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->
            AddDeviceToUserScreen(onCloseClick = {
                navController.popBackStack()
            })
        }
    }

}