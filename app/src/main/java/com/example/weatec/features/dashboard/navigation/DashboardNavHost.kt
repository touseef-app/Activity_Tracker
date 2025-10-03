package com.example.weatec.features.dashboard.navigation

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.MainViewModel
import com.example.weatec.R
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoAccessView
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardViewModel
import com.example.weatec.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.example.weatec.features.drawer.presentation.DrawerItem
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.drawer.presentation.onDrawerItemSelection
import com.example.weatec.features.incidents.navigation.IncidentComments
import com.example.weatec.features.incidents.navigation.IncidentsList
import com.example.weatec.features.users.navigation.UsersList
import com.example.weatec.navigation.TabsNav

fun NavGraphBuilder.dashboardTabNavGraph(
    rootController: NavHostController, tabNavController: NavHostController
) {
    navigation<DashboardGraph>(startDestination = Dashboard) {
        composable<Dashboard> { backStackEntry ->
            if (!PermissionsManager.canViewModule(Module.Dashboard.List)) {
                val drawerController = LocalDrawerController.current
                Column {
                    NavBar(
                        title = stringResource(R.string.dashboard),
                        leftIcon = painterResource(R.drawable.hamburger),
                        onLeftClick = { drawerController.open() })
                    NoAccessView()
                }
            } else {
                val parentEntry = remember(backStackEntry) {
                    rootController.getBackStackEntry(TabsNav)
                }
                val viewModel: DashboardViewModel = hiltViewModel(parentEntry)
                val mainViewModel: MainViewModel = hiltViewModel(parentEntry)
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val coroutineScope = rememberCoroutineScope()

                DashboardScreen(
                    viewModel,
                    onSearchUserClick = { userName ->
                        tabNavController.navigate(UsersList(userName)) {
                            launchSingleTop = true
                            restoreState = true
                            tabNavController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                        }

                    },
                    onOpenIncidentsClick = {
                        rootController.navigate(OpenIncidents)
                    }, onViewCommentsClick = {
                        rootController.navigate(IncidentComments(true))
                    }, onOpenLocalIncidents = { selectedOption ->
                        if (selectedOption == "OPEN" && PermissionsManager.canViewModule(Module.UnreviewedFlags.List)){
                            onDrawerItemSelection(
                                DrawerItem.UnreviewedFlags,
                                rootController,
                                mainViewModel,
                                drawerState,
                                coroutineScope
                            )
                        } else {
                            tabNavController.navigate(
                                IncidentsList(filterStatus = selectedOption)
                            ) {
                                popUpTo(0) {
                                    inclusive = false
                                }
                            }
                        }
                    }
                )
            }
        }
    }

}

fun NavGraphBuilder.dashboardNavGraph(navController: NavHostController, tabsNavController: NavHostController) {
    navigation<DashboardGraph>(startDestination = OpenIncidents) {
        composable<OpenIncidents> {
            OpenIncidentsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onOpenUserIncidents = { id, userName ->
                    navController.popBackStack()
                    tabsNavController.navigate(
                        IncidentsList(filterStatus = "WaitingForWMRC",userId = id , name = userName)
                    ) {
                        popUpTo(0) {
                            inclusive = false
                        }
                    }
                }
            )
        }
    }

}