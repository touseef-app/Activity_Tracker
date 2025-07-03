package com.example.weatec.features.roles.navigation

import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.R
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.features.incidents.navigation.IncidentsList
import com.example.weatec.features.roles.presentation.CommonDataViewModel
import com.example.weatec.features.roles.presentation.assign_permission.AssignPermissionsScreen
import com.example.weatec.features.roles.presentation.roles_list_screen.RolesListScreen
import com.example.weatec.features.usage_record.navigation.UsageRecordDetails

fun NavGraphBuilder.rolesNavGraph(
    navController: NavHostController
) {

    navigation<RolesGraph>(startDestination = RolesList) {

        composable<RolesList> { backStackEntry ->
            val context = LocalContext.current
            RolesListScreen(
                onRoleClick = { role ->
                    if (PermissionsManager.canViewModule(Module.Roles.View)) {
                        navController.navigate(AssignPermissions(role.id ?: 0, role.name ?: ""))
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT).show()
                    }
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