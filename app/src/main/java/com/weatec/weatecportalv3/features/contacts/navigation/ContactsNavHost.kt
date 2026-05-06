package com.weatec.weatecportalv3.features.contacts.navigation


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

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.presentation.contact_details_screen.ContactDetailsScreen
import com.weatec.weatecportalv3.features.contacts.presentation.contacts_filter_screen.ContactsFilterScreen
import com.weatec.weatecportalv3.features.contacts.presentation.contacts_filter_screen.ContactsFilterViewModel
import com.weatec.weatecportalv3.features.contacts.presentation.contacts_list_screen.ContactsListScreen
import com.weatec.weatecportalv3.features.contacts.presentation.contacts_list_screen.ContactsListViewModel
import com.weatec.weatecportalv3.features.contacts.presentation.new_contact_screen.NewContactScreen
import com.weatec.weatecportalv3.features.users.navigation.EditUser
import kotlinx.serialization.json.Json

fun NavGraphBuilder.contactsNavGraph(
    navController: NavHostController
) {

    navigation<ContactsGraph>(startDestination = ContactsList) {

        composable<ContactsList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ContactsGraph)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            ContactsListScreen(viewModel = viewModel, onFilterClick = {
                navController.navigate(ContactsFilter)
            }, onAddClick = {
                navController.navigate(NewContact())
            }, onContactClick = {
                if (PermissionsManager.canViewModule(Module.Contacts.View)) {
                    navController.navigate(ContactDetails(it.contactId))
                } else {
                    AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                        .show()
                }
            })
        }



        composable<NewContact> { backStackEntry ->
            val params: NewContact = backStackEntry.toRoute()
            val contact: Contact? = params.contactJson?.let { json ->
                Json.decodeFromString(Contact.serializer(), json)
            }

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ContactsGraph)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            NewContactScreen(
                navController = navController,
                contact = contact,
                onBackClick = {
                    navController.popBackStack()
                }, onContactAdd = {
                    navController.popBackStack()
                    if (contact ==  null) {
                        viewModel.presetFilters()
                    }
                })
        }

        composable<ContactDetails> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ContactsGraph)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            ContactDetailsScreen(onBackClick = {
                navController.popBackStack()
            }, onLinkedUserClick = { userId ->
                navController.navigate(EditUser(userId))
            },
                onContactDelete = { contact ->
                navController.popBackStack()
                viewModel.contactDeleted(contact.contactId)
            }, onContactUpdate = {
                viewModel.presetFilters()
                navController.popBackStack()
            })
        }

        dialog<ContactsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(ContactsGraph)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: ContactsFilterViewModel = hiltViewModel(parentEntry)

            ContactsFilterScreen(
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

    }

}