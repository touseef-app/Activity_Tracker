package com.weatec.weatecportalv3.features.users.navigation

import android.annotation.SuppressLint
import android.widget.Toast

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.navigation.NewContact
import com.weatec.weatecportalv3.features.contacts.presentation.assign_contact_screen.AssignContactScreen
import com.weatec.weatecportalv3.features.contacts.presentation.new_contact_screen.NewContactScreen
import com.weatec.weatecportalv3.features.devices.navigation.AddDeviceToUser
import com.weatec.weatecportalv3.features.devices.navigation.DeviceDetails
import com.weatec.weatecportalv3.features.devices.presentation.add_device_to_user.AddDeviceToUserScreen
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentsList
import com.weatec.weatecportalv3.features.users.presentation.add_user_screen.AddUserScreen
import com.weatec.weatecportalv3.features.users.presentation.edit_user_screen.EditUserScreen
import com.weatec.weatecportalv3.features.users.presentation.users_filter_screen.UsersFilterScreen
import com.weatec.weatecportalv3.features.users.presentation.users_filter_screen.UsersFilterViewModel
import com.weatec.weatecportalv3.features.users.presentation.users_list_screen.UsersListScreen
import com.weatec.weatecportalv3.features.users.presentation.users_list_screen.UsersListViewModel
import com.weatec.weatecportalv3.navigation.TabsNav
import kotlinx.serialization.json.Json

fun NavGraphBuilder.usersTabNavGraph(
    rootController: NavHostController,
    navController: NavHostController
) {

    navigation<UsersGraph>(startDestination = UsersList()) {

        composable<UsersList> { backStackEntry ->
            val context = LocalContext.current
            if (!PermissionsManager.canViewModule(Module.Users.List)) {
                val drawerController = LocalDrawerController.current
                Column {
                    NavBar(
                        title = stringResource(R.string.users),
                        leftIcon = painterResource(R.drawable.hamburger),
                        onLeftClick = { drawerController.open() })
                    NoAccessView()
                }
            } else {
                val args = backStackEntry.toRoute<UsersList>()

                val parentEntry = remember(backStackEntry) {
                    rootController.getBackStackEntry(TabsNav)
                }
                val viewModel: UsersListViewModel = hiltViewModel(parentEntry)
                LaunchedEffect(args.fromDashboard) {
                    if (args.fromDashboard != "") {
                        viewModel.updateFilters(userName = args.fromDashboard, null, null)
                    }
                }

                UsersListScreen(viewModel, onFilterClick = {
                    navController.navigate(UsersFilter)
                }, onAddClick = {
                    rootController.navigate(AddUser)
                }, onUserClick = { user ->
                    if (PermissionsManager.canViewModule(Module.Users.View)) {
                        rootController.navigate(EditUser(user.userId ?: 0))
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                })
            }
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
                    viewModel.updateFilters(
                        filters.userName,
                        filters.companyName,
                        filters.selectedUserType
                    )
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                }
            )
        }
    }

}

@SuppressLint("UnusedBoxWithConstraintsScope")
fun NavGraphBuilder.usersNavGraph(
    navController: NavHostController,
    tabsNavController: NavHostController
) {

    navigation<UsersGraph>(startDestination = AddUser) {

        composable<AddUser> { backStackEntry ->
            AddUserScreen(
                navController = navController,
                onBackClick = {
                    navController.popBackStack()
                },
                onAssignContactClick = { label, contact ->
                    val contactJson = Json.encodeToString(Contact.serializer(), contact)
                    navController.navigate(
                        AssignContact(
                            contactLabel = label, fromAddUserScreen = true,
                            contactJson = contactJson
                        )
                    )
                }
            )
        }

        composable<AssignContact> { backStackEntry ->
            val obj: AssignContact = backStackEntry.toRoute()
            AssignContactScreen(
                navController = navController,
                contactLabel = obj.contactLabel,
                fromAddUserScreen = obj.fromAddUserScreen,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddNewClick = {
                    navController.navigate(NewContact())
                },
                onAddFromUserInfoClick = {
                    navController.navigate(NewContact(obj.contactJson))
                }
            )
        }

        composable<EditContact> { backStackEntry ->
            val params: EditContact = backStackEntry.toRoute()
            val contact = Json.decodeFromString(Contact.serializer(), params.contactJson)
/*            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ContactsGraph)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)*/

            NewContactScreen(
                navController = navController,
                contactCategory = params.contactCategory,
                contact = contact,
                isUpdating = true,
                onBackClick = {
                    navController.popBackStack()
                }, onContactAdd = {
                    navController.popBackStack()
                })
        }

        composable<EditUser> { backStackEntry ->
            EditUserScreen(
                navController = navController,
                viewModel = hiltViewModel(),
                onGoToIncident = { userId, userName ->
                    navController.popBackStack()
                    tabsNavController.navigate(
                        IncidentsList(userId = userId, name = userName)
                    ) {
                        popUpTo(0) {
                            inclusive = false
                        }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onAddDeviceToUserClick = { userId ->
                    navController.navigate(AddDeviceToUser(userId = userId))
                },
                onEditDeviceClick = { userId ->
                    navController.navigate(DeviceDetails(id = userId))
                },
                onAssignContactClick = { label ->
                    navController.navigate(
                        AssignContact(
                            contactLabel = label
                        )
                    )
                },
                onEditContactClick = { category, contact ->
                    val contactJson = Json.encodeToString(Contact.serializer(), contact)

                    navController.navigate(
                        EditContact(
                            contactCategory = category,
                            contactJson = contactJson
                        )
                    )
                }
            )
        }

        composable<AddDeviceToUser> { backStackEntry ->
            val params: AddDeviceToUser = backStackEntry.toRoute()
            AddDeviceToUserScreen(
                userId = params.userId,
                onCloseClick = {
                    navController.popBackStack()
                })
        }
    }

}