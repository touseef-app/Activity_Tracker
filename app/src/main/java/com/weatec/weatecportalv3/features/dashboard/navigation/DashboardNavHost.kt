package com.weatec.weatecportalv3.features.dashboard.navigation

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
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.MainViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard.DashboardScreen
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard.DashboardViewModel
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen.DashboardCommentsScreen
import com.weatec.weatecportalv3.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerItem
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.drawer.presentation.onDrawerItemSelection
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentDetails
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentsList
import com.weatec.weatecportalv3.features.users.navigation.UsersList
import com.weatec.weatecportalv3.navigation.TabsNav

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
                        rootController.navigate(DashboardComments)
                    }, onOpenLocalIncidents = { selectedOption ->
                        if (selectedOption == "OPEN" && PermissionsManager.canViewModule(Module.UnreviewedFlags.List)) {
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
                    }, onIncidentClick = { id ->
                        rootController.navigate(IncidentDetails(id = id))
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
                        IncidentsList(filterStatus = "Not Closed", userId = id, name = userName)
                    ) {
                        popUpTo(0) {
                            inclusive = false
                        }
                    }
                }
            )
        }

        composable<DashboardComments> { backStackEntry ->
            DashboardCommentsScreen(
                 onBackClick = {
                    navController.popBackStack()
                }, onIncidentClick = { id ->
                    navController.navigate(IncidentDetails(id = id))
                })
        }
    }

}