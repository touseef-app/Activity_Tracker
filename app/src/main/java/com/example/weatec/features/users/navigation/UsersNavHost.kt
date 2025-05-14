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
import com.example.weatec.features.devices.presentation.add_device_to_user.AddDeviceToUserScreen
import com.example.weatec.features.users.presentation.add_user_screen.AddUserScreen
import com.example.weatec.features.users.presentation.assign_contact_screen.AssignContactScreen
import com.example.weatec.features.users.presentation.edit_user_screen.EditUserScreen
import com.example.weatec.features.users.presentation.new_contact_screen.NewContactScreen
import com.example.weatec.features.users.presentation.users_filter_screen.UsersFilterScreen
import com.example.weatec.features.users.presentation.users_list_screen.UsersListScreen
import com.example.weatec.features.users.presentation.users_list_screen.UsersListViewModel

fun NavGraphBuilder.usersTabNavGraph(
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
                rootController.navigate(AddUserScreen)
            }, onUserClick = { user ->
                rootController.navigate(EditUserScreen)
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
    }

}

fun NavGraphBuilder.usersNavGraph(
    navController: NavHostController
) {

    navigation<UsersGraph>(startDestination = AddUserScreen) {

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