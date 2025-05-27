package com.example.weatec.features.contacts.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.features.contacts.presentation.contact_details_screen.ContactDetailsScreen
import com.example.weatec.features.contacts.presentation.contacts_filter_screen.ContactsFilterScreen
import com.example.weatec.features.contacts.presentation.contacts_filter_screen.ContactsFilterViewModel
import com.example.weatec.features.contacts.presentation.contacts_list_screen.ContactsListScreen
import com.example.weatec.features.contacts.presentation.contacts_list_screen.ContactsListViewModel
import com.example.weatec.features.contacts.presentation.new_contact_screen.NewContactScreen
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.navigation.DevicesFilter
import com.example.weatec.features.devices.presentation.devices_filter_screen.DevicesFilterScreen
import com.example.weatec.features.devices.presentation.devices_filter_screen.DevicesFilterViewModel
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.navigation.Contacts
import com.example.weatec.navigation.TabsNav

fun NavGraphBuilder.contactsNavGraph(
    navController: NavHostController
) {

    navigation<ContactsGraph>(startDestination = Contacts) {

        composable<Contacts> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Contacts)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            ContactsListScreen(
                viewModel = viewModel,
                onFilterClick = {
                    navController.navigate(ContactsFilter)
                },
                onAddClick = {
                    navController.navigate(NewContact)
                },
                onContactClick = {
                    navController.navigate(ContactDetails(it.contactId))
                }
            )
        }



        composable<NewContact> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Contacts)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            NewContactScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onContactAdd = {
                    navController.popBackStack()
                    viewModel.presetFilters()
                }
            )
        }

        composable<ContactDetails> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Contacts)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)

            ContactDetailsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onContactDelete = { contact ->
                    navController.popBackStack()
                    viewModel.contactDeleted(contact.contactId)
                },
                onContactUpdate = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                }
            )
        }

        dialog<ContactsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Contacts)
            }
            val viewModel: ContactsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: ContactsFilterViewModel = hiltViewModel(parentEntry)

            ContactsFilterScreen(
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value,
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                }, onResetFiltersClick = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                }, onCloseClick = {
                    navController.popBackStack()
                }
            )
        }

    }

}