package com.weatec.weatecportalv3.features.incidents.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.weatec.weatecportalv3.features.users.data.UserType
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.AppCommonDataViewModel
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard.DashboardViewModel
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen.DashboardCommentsViewModel
import com.weatec.weatecportalv3.features.devices.navigation.DeviceDetails
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.incidents.presentation.close_multiple_incidents.CloseMultipleIncidentsScreen
import com.weatec.weatecportalv3.features.incidents.presentation.close_multiple_incidents.CloseMultipleIncidentsViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.incident_comment.IncidentCommentScreen
import com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen.IncidentDetailsScreen
import com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen.OpenedIncidentInfo
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFilterViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFiltersScreen
import com.weatec.weatecportalv3.features.incidents.presentation.incidents_list.IncidentsListScreen
import com.weatec.weatecportalv3.features.incidents.presentation.incidents_list.IncidentsListViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.unreviewed_flags.UnreviewedFlagsScreen
import com.weatec.weatecportalv3.features.users.navigation.EditUser
import com.weatec.weatecportalv3.navigation.TabsNav

fun NavGraphBuilder.incidentsTabNavGraph(
    rootController: NavHostController, navController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentsList()) {

        composable<IncidentsList> { backStackEntry ->
            if (!PermissionsManager.canViewModule(Module.LocalIncidents.List)) {
                val drawerController = LocalDrawerController.current
                Column {
                    NavBar(
                        title = stringResource(R.string.incidents),
                        leftIcon = painterResource(R.drawable.hamburger),
                        onLeftClick = { drawerController.open() })
                    NoAccessView()
                }
            } else {
                val args = backStackEntry.toRoute<IncidentsList>()
                val parentEntry = remember(backStackEntry) {
                    rootController.getBackStackEntry(TabsNav)
                }
                val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
                viewModel.filterForStatus = args.filterStatus
                val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

                IncidentsListScreen(
                    viewModel,
                    filterViewModel,
                    userId = args.userId,
                    name = args.name,
                    onFilterClick = {
                        navController.navigate(IncidentsFilter)
                    },
                    onIncidentClick = { obj ->
                        rootController.navigate(IncidentDetails(id = obj.incidentId ?: 0))
                    })
            }
        }

        dialog<IncidentsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                rootController.getBackStackEntry(TabsNav)
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            IncidentListFiltersScreen(
                false,
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value ?: IncidentListFilters(),
                onActionClick = { filters ->
                    viewModel.filterForStatus = null
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.filterForStatus = null
                    viewModel.presetFilters(filterViewModel.filtersState.value.statusesList)
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

    }
}

fun NavGraphBuilder.incidentsNavGraph(
    navController: NavHostController,
    tabNavController: NavHostController
) {

    navigation<IncidentsGraph>(startDestination = IncidentDetails::class) {

        composable<IncidentDetails> { backStackEntry ->
            val appState = AppState.currentUser.collectAsState()
            val args = backStackEntry.toRoute<IncidentDetails>()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(
                    if (args.userId != null && !args.fromDashboardComments) MyIncidentsList(
                        args.userId
                    ) else TabsNav
                )
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
            var closeMultipleViewModel: CloseMultipleIncidentsViewModel? = null
            if (args.fromCloseMultiple) {
                val parentEntryCloseMultiple = remember(backStackEntry) {
                    navController.getBackStackEntry(CloseMultipleIncidents)
                }
                closeMultipleViewModel =
                    hiltViewModel(parentEntryCloseMultiple)
            }

            val parentEntry2 = remember(backStackEntry) {
                navController.getBackStackEntry(TabsNav)
            }
            val commentsViewModel: DashboardCommentsViewModel = hiltViewModel(parentEntry2)
            val commentsState by commentsViewModel.incidentCommentsState.collectAsState()
            LaunchedEffect(commentsState.commentsState) {
                if (commentsState.commentsState == DataState.Success) {

                }
            }

            val parentEntry3 = remember(backStackEntry) {
                navController.getBackStackEntry(TabsNav)
            }
            val dashboardViewModel: DashboardViewModel = hiltViewModel(parentEntry3)
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry3)

            IncidentDetailsScreen(
                appCommonDataViewModel = appCommonDataViewModel,
                onBackClick = {
                navController.popBackStack()
            }, onNextIncidentClick = { obj ->
                // check if details were opened from dashboard or Dashboard comments screen
                if (args.fromDashboardComments) {
                    // checks if incident was opened from a commens so we load incident from next comment
                    if (obj.commentId != null) {
                        var list = commentsViewModel.incidentCommentsState.value.commentsList
                        val nextIndex = list.indexOfFirst { it.commentId == obj.commentId } + 1
                        if (nextIndex == list.size) {
                            commentsViewModel.loadNextPage()
                            list = commentsViewModel.incidentCommentsState.value.commentsList
                        }
                        if (nextIndex < list.size) {
                            commentsViewModel.requestScrollTo(nextIndex)
                            return@IncidentDetailsScreen OpenedIncidentInfo(
                                list[nextIndex].linkedIncidentId,
                                list[nextIndex].commentId
                            )
                        }
                    } else {
                        // this means it was opened for incident of a user with role USER
                        val list = dashboardViewModel.dashboardState.value.incidentsList
                        val nextIndex = list.indexOfFirst { it.incidentId == obj.incidentId } + 1
                        if (nextIndex < list.size) {
                            return@IncidentDetailsScreen OpenedIncidentInfo(
                                list[nextIndex].incidentId,
                                null
                            )
                        }
                    }
                    navController.popBackStack()
                    // if it was opened from dashboard incidents list for USER role open my incidents
                    if (appState.value?.role == UserType.USER.label && obj.commentId == null) {
                        navController.navigate(MyIncidentsList(AppState.currentUser.value?.userId)) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        return@IncidentDetailsScreen null
                    }
                } else {
                    val list =
                        if (args.fromCloseMultiple && closeMultipleViewModel != null) closeMultipleViewModel.incidents.value else viewModel.incidents.value
                    val nextIndex =
                        list.indexOfFirst { it.incidentId == obj.incidentId } + 1
                    if (nextIndex < list.size) {
                        if (args.fromCloseMultiple) {
                            closeMultipleViewModel?.requestScrollTo(nextIndex)
                        } else {
                            viewModel.requestScrollTo(nextIndex)
                        }
                        return@IncidentDetailsScreen OpenedIncidentInfo(
                            list[nextIndex].incidentId,
                            null
                        )
                    }
                    val emptyList = list.isEmpty()
                    navController.popBackStack()
                    // If opened from a comment (empty list case), load the Incidents tab to follow web flow.
                    if (emptyList && !(args.fromCloseMultiple)) {
                        tabNavController.navigate(IncidentsList(filterStatus = "Not Closed")) {
                            launchSingleTop = true
                            restoreState = true
                            tabNavController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                        }
                    }
                }
                return@IncidentDetailsScreen null
            },
                onDeviceClick = { deviceId ->
                    navController.navigate(DeviceDetails(deviceId))
                },
                onUserClick = { userId ->
                    navController.navigate(EditUser(userId))
                })
        }

        composable<DeepLinkIncidentDetails> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(TabsNav)
            }
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)

            IncidentDetailsScreen(
                appCommonDataViewModel = appCommonDataViewModel,
                onBackClick = {
                navController.popBackStack()
            }, onNextIncidentClick = { _ ->
                navController.popBackStack()
                return@IncidentDetailsScreen null
            },
                onDeviceClick = {

                },
                onUserClick = {

                })
        }

        composable<DeepLinkCommentOnIncident> { backStackEntry ->
            IncidentCommentScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<MyIncidentsList> { backStackEntry ->
            val args = backStackEntry.toRoute<MyIncidentsList>()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(MyIncidentsList(args.userId))
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            IncidentsListScreen(viewModel, filterViewModel, onFilterClick = {
                navController.navigate(MyIncidentsFilter(args.userId))
            }, onIncidentClick = { obj ->
                navController.navigate(
                    IncidentDetails(
                        id = obj.incidentId ?: 0, userId = args.userId
                    )
                )
            })
        }

        dialog<MyIncidentsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->
            val args = backStackEntry.toRoute<MyIncidentsFilter>()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(MyIncidentsList(args.userId))
            }
            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            IncidentListFiltersScreen(
                false,
                showingMyIncidents = true,
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value ?: IncidentListFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters(filterViewModel.filtersState.value.statusesList)
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

        composable<CloseMultipleIncidents> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CloseMultipleIncidents)
            }
            val viewModel: CloseMultipleIncidentsViewModel = hiltViewModel(parentEntry)
            viewModel.filterForStatus = "All"
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            CloseMultipleIncidentsScreen(
                viewModel,
                filterViewModel,
                onFilterClick = {
                    navController.navigate(CloseMultipleIncidentsFilter)
                },
                onIncidentClick = { id ->
                    navController.navigate(
                        IncidentDetails(
                            id = id,
                            fromCloseMultiple = true
                        )
                    )
                })
        }


        dialog<CloseMultipleIncidentsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CloseMultipleIncidents)
            }
            val viewModel: CloseMultipleIncidentsViewModel = hiltViewModel(parentEntry)
            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            IncidentListFiltersScreen(
                true,
                viewModel = filterViewModel,
                filters = viewModel.selectedFilters.value ?: IncidentListFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters(filterViewModel.filtersState.value.statusesList)
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

        composable<UnreviewedFlags> { backStackEntry ->
//            val args = backStackEntry.toRoute<MyIncidentsList>()
//            val parentEntry = remember(backStackEntry) {
//                navController.getBackStackEntry(MyIncidentsList(args.userId))
//            }
//            val viewModel: IncidentsListViewModel = hiltViewModel(parentEntry)
//            val filterViewModel: IncidentListFilterViewModel = hiltViewModel(parentEntry)

            UnreviewedFlagsScreen()
        }
    }
}