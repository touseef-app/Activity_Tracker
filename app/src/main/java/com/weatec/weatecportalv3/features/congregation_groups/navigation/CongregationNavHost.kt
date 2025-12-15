package com.weatec.weatecportalv3.features.congregation_groups.navigation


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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.congregation_groups.presentation.congregation_defaults.CongregationDefaultsScreen
import com.weatec.weatecportalv3.features.congregation_groups.presentation.create_user_group.CreateUserGroupScreen
import com.weatec.weatecportalv3.features.congregation_groups.presentation.user_group_details.UserGroupDetailsScreen
import com.weatec.weatecportalv3.features.congregation_groups.presentation.user_groups.UserGroupsListScreen
import com.weatec.weatecportalv3.features.congregation_groups.presentation.user_groups.UserGroupsListViewModel
import com.weatec.weatecportalv3.features.congregation_groups.presentation.user_groups_filter_screen.UserGroupsFilterScreen
import com.weatec.weatecportalv3.features.contacts.navigation.NewContact
import com.weatec.weatecportalv3.features.contacts.presentation.assign_contact_screen.AssignContactScreen
import com.weatec.weatecportalv3.features.users.navigation.EditUser

fun NavGraphBuilder.congregationNavGraph(
    navController: NavHostController
) {
    navigation<CongregationGraph>(startDestination = CongregationDefaults) {
        composable<CongregationDefaults> { backStackEntry ->
            val title = stringResource(R.string.add_wmrc_contact_title)
            CongregationDefaultsScreen(
                navController,
                onSelectContactClick = {
                    navController.navigate(AssignCongregationContact(title))
                },
                onUpdateContactClick = {
                    navController.navigate(AssignCongregationContact(it))
                }
            )
        }

        composable<AssignCongregationContact> { backStackEntry ->
            val obj: AssignCongregationContact = backStackEntry.toRoute()
            AssignContactScreen(
                navController = navController,
                title = obj.title,
                contactLabel = ContactCategory.WMRC,
                showWMRCFilters = true,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddNewClick = {
                    navController.navigate(NewContact)
                }
            )
        }

        composable<UserGroups> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UserGroups)
            }
            val viewModel: UserGroupsListViewModel = hiltViewModel(parentEntry)

            UserGroupsListScreen(viewModel = viewModel, onFilterClick = {
                navController.navigate(UserGroupsFilter)
            }, onAddClick = {
                navController.navigate(CreateUserGroup)
            }, onGroupClick = {
                if (PermissionsManager.canViewModule(Module.Groups.View)) {
                    navController.navigate(UserGroupDetails(it.groupId))
                } else {
                    AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                        .show()
                }
            })
        }

        dialog<UserGroupsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UserGroups)
            }
            val viewModel: UserGroupsListViewModel = hiltViewModel(parentEntry)

            UserGroupsFilterScreen(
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

        composable<CreateUserGroup> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UserGroups)
            }
            val viewModel: UserGroupsListViewModel = hiltViewModel(parentEntry)
            CreateUserGroupScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCreate = {
                    navController.popBackStack()
                    viewModel.presetFilters()
                }
            )
        }

        composable<UserGroupDetails> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UserGroups)
            }
            val viewModel: UserGroupsListViewModel = hiltViewModel(parentEntry)
            val title = stringResource(R.string.add_wmrc_contact_title)
            UserGroupDetailsScreen(
                navController = navController,
                onBackClick = {
                    navController.popBackStack()
                },
                onUpdate = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                },
                onDelete = {
                    navController.popBackStack()
                    viewModel.groupDeleted(it?.groupId ?: -1)
                },
                onSelectContactClick = {
                    navController.navigate(AssignCongregationContact(title))
                },
                onUpdateContactClick = {
                    navController.navigate(AssignCongregationContact(it))
                },
                onUserClick = {
                    if (PermissionsManager.canViewModule(Module.Users.View)) {
                        navController.navigate(EditUser(it))
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            )
        }
    }

}