package com.example.weatec.features.congregation_groups.navigation

import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.R
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.features.congregation_groups.presentation.congregation_defaults.CongregationDefaultsScreen
import com.example.weatec.features.contacts.navigation.NewContact
import com.example.weatec.features.contacts.presentation.assign_contact_screen.AssignContactScreen
import com.example.weatec.features.users.navigation.AssignContact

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
    }

}