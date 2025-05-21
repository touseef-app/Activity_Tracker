package com.example.weatec.features.users.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.devices.navigation.AddDeviceToUser
import com.example.weatec.features.devices.presentation.add_device_to_user.AddDeviceToUserScreen
import com.example.weatec.features.users.presentation.add_user_screen.AddUserScreen
import com.example.weatec.features.users.presentation.assign_contact_screen.AssignContactScreen
import com.example.weatec.features.users.presentation.edit_user_screen.EditUserScreen
import com.example.weatec.features.users.presentation.new_contact_screen.NewContactScreen
import com.example.weatec.features.users.presentation.users_filter_screen.UsersFilterScreen
import com.example.weatec.features.users.presentation.users_filter_screen.UsersFilterViewModel
import com.example.weatec.features.users.presentation.users_list_screen.UsersListScreen
import com.example.weatec.features.users.presentation.users_list_screen.UsersListViewModel
import com.example.weatec.navigation.TabsNav

fun NavGraphBuilder.usersTabNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {

    navigation<UsersGraph>(startDestination = UsersList()) {

        composable<UsersList> { backStackEntry ->
            val args = backStackEntry.toRoute<UsersList>()

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)
            LaunchedEffect(args.fromDashboard) {
                if(args.fromDashboard != ""){
                    viewModel.updateFilters(userName = args.fromDashboard, null, null)
                }
            }

            UsersListScreen(viewModel, onFilterClick = {
                navController.navigate(UsersFilter)
            }, userNameToSearch = args.fromDashboard, onAddClick = {
                rootController.navigate(AddUser)
            }, onUserClick = { user ->
                rootController.navigate(EditUser)
            })
        }

        dialog<UsersFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: UsersListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: UsersFilterViewModel = hiltViewModel(parentEntry)

            UsersFilterScreen(
                viewModel = filterViewModel,
                viewModel.selectedFilters.value,
                onActionClick = { filters ->
                viewModel.updateFilters(filters.userName, filters.companyName, filters.selectedUserType)
                navController.popBackStack() },
                onCloseClick = {
                navController.popBackStack()
                }
            )
        }
    }

}

fun NavGraphBuilder.usersNavGraph(
    navController: NavHostController
) {

    navigation<UsersGraph>(startDestination = AddUser) {

        composable<AddUser> { backStackEntry ->
            AddUserScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAssignContactClick = { label ->
                    navController.navigate(
                        AssignContact(
                            contactLabel = label
                        )
                    )
                }
            )
        }

        composable<AssignContact> { backStackEntry ->
            val obj: AssignContact = backStackEntry.toRoute()
            AssignContactScreen(
                contactLabel = obj.contactLabel,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddNewClick = {
                    navController.navigate(NewContact)
                }
            )
        }

        composable<NewContact> { backStackEntry ->
            NewContactScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<EditUser> { backStackEntry ->
            EditUserScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddDeviceToUserClick = {
                    navController.navigate(AddDeviceToUser)
                }
            )
        }

        dialog<AddDeviceToUser>(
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