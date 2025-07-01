package com.example.weatec.features.roles.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.incidents.navigation.IncidentsList
import com.example.weatec.features.roles.presentation.CommonDataViewModel
import com.example.weatec.features.roles.presentation.assign_permission.AssignPermissionsScreen
import com.example.weatec.features.roles.presentation.roles_list_screen.RolesListScreen

fun NavGraphBuilder.rolesNavGraph(
    navController: NavHostController
) {

    navigation<RolesGraph>(startDestination = RolesList) {

        composable<RolesList> { backStackEntry ->
            RolesListScreen(
                onRoleClick = { role ->
                    navController.navigate(AssignPermissions(role.id ?: 0, role.name ?: ""))
                })
        }

        composable<AssignPermissions> { backStackEntry ->
            val roleName = backStackEntry.toRoute<AssignPermissions>().roleName
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RolesGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            AssignPermissionsScreen(
                commonDataViewModel = commonDataViewModel,
                roleName = roleName,
                onBackClick = {
                    navController.popBackStack()
                })
        }

    }

}