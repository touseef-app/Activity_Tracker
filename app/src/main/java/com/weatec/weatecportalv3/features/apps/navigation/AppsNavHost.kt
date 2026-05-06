package com.weatec.weatecportalv3.features.apps.navigation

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
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.CategoriesCommonDataViewModel
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.app_categories_filter_screen.AppCategoriesFilterScreen
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.app_categories_filter_screen.AppCategoriesFilterViewModel
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.app_categories_list.AppCategoriesListScreen
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.app_categories_list.AppCategoriesListViewModel
import com.weatec.weatecportalv3.features.apps.presentation.app_categories.add_app_categories_dialog.AddAppCategoryDialog
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.app_groups_list.AppGroupsListScreen
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.app_groups_list.AppGroupsListViewModel
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.edit_app_group.EditAppGroupScreen
import com.weatec.weatecportalv3.features.apps.presentation.app_usage_length.app_usage_length_filters.AppUsageLengthFiltersScreen
import com.weatec.weatecportalv3.features.apps.presentation.app_usage_length.app_usage_length_list.AppUsageLengthScreen
import com.weatec.weatecportalv3.features.apps.presentation.app_usage_length.app_usage_length_list.AppUsageLengthViewModel
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppGroupsFilterScreen
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.apps.presentation.app_information.AppsInformationListScreen
import com.weatec.weatecportalv3.features.apps.presentation.apps_filter_screen.AppsFilterScreen
import com.weatec.weatecportalv3.features.apps.presentation.apps_filter_screen.AppsFilterViewModel
import com.weatec.weatecportalv3.features.apps.presentation.apps_list_screen.AppsListScreen
import com.weatec.weatecportalv3.features.apps.presentation.apps_list_screen.AppsListViewModel
import com.weatec.weatecportalv3.features.apps.presentation.check_apps.CheckAppsScreen
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.AppCommonDataViewModel
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.EditAppScreen
import com.weatec.weatecportalv3.features.apps.presentation.unacceptable_incident_setting.UnacceptableIncidentSettingScreen
import com.weatec.weatecportalv3.features.settings.navigation.EditSettingDetails
import kotlinx.serialization.json.Json

fun NavGraphBuilder.appsNavGraph(
    navController: NavHostController
) {

    navigation<AppsGraph>(startDestination = AppsList) {

        composable<AppsList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)

            AppsListScreen(
                viewModel = viewModel,
                appCommonDataViewModel = appCommonDataViewModel,
                onFilterClick = {
                    navController.navigate(AppsFilter)
                },
                onAddClick = {
                    navController.navigate(EditApp(null))
                },
                onAppGroupsClick = {
                    navController.navigate(AppGroups)
                },
                onAppClick = {
                    if (PermissionsManager.canViewModule(Module.Apps.View)) {
                        appCommonDataViewModel.getUsersForFilters()
                        if (it.categorization?.otherDevice?.categoryName == "NewApp" || it.categorization?.otherDevice?.categoryId == 163) {
                            navController.navigate(EditApp(it.id ?: 0, isUnCategorizedApp = true))
                        } else {
                            navController.navigate(EditApp(it.id ?: 0))
                        }
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
                onAppCategoriesClick = {
                    navController.navigate(AppCategories(fromDrawer = false))
                },
                onUnacceptableIncidentSettingClick = {
                    navController.navigate(UnacceptableIncidentSetting)
                },
                onNewAppEmailSettingClick = {
                    navController.navigate(
                        EditSettingDetails(
                            126,
                            R.string.new_app_email_setting
                        )
                    )
                },
                onEnableDisableNewAppEmailSettingClick = {
                    navController.navigate(
                        EditSettingDetails(
                            54,
                            R.string.enable_disable_new_app_email_setting
                        )
                    )
                },
                onUserAssignedAppLisClick = {
                    appCommonDataViewModel.getUsersForFilters()
                    navController.navigate(FilteredAppsList(userAppList = true))
                },
                onAppUsageLengthClick = {
                    navController.navigate(AppUsageLengthPanel)
                })
        }

        dialog<AppsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: AppsFilterViewModel = hiltViewModel(parentEntry)

            AppsFilterScreen(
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

        composable<AppGroups> { backStackEntry ->

/*            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppGroups)
            }*/
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val viewModel: AppGroupsListViewModel = hiltViewModel(parentEntry)

            AppGroupsListScreen(
                viewModel = viewModel,
                onAppGroupClick = { selectedAppGroupId ->
                    if (PermissionsManager.canViewModule(Module.AppGroup.View)) {
                        navController.navigate(EditAppGroup(selectedAppGroupId))
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
                onFilterClick = {
                    navController.navigate(AppGroupsFilter)
                }, onBackClick = {
                    navController.popBackStack()
                })
        }

        dialog<AppGroupsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppGroups)
            }
            val viewModel: AppGroupsListViewModel = hiltViewModel(parentEntry)

            AppGroupsFilterScreen(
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

        composable<EditApp> { backStackEntry ->
            val params: EditApp = backStackEntry.toRoute()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)

            val parentEntry2 = remember(backStackEntry) {
                val route = when {
                    params.userAppList == true -> FilteredAppsList(userAppList = true)
                    else -> AppsGraph
                }
                navController.getBackStackEntry(route)
            }
            val listViewModel: AppsListViewModel = hiltViewModel(parentEntry2)

            EditAppScreen(
                viewModel = hiltViewModel(), appCommonDataViewModel,
                fromDrawer = params.fromDrawer,
                onBackClick = {
                    navController.popBackStack()
                }, onAppDelete = { app ->
                    navController.popBackStack()
                    listViewModel.appDeleted(app.id ?: -1)
                }, onAppUpdate = {
                    listViewModel.presetFilters()
                    navController.popBackStack()
                }, onSearchNewAppClick = {
                    navController.popBackStack()
                    navController.navigate(FilteredAppsList(newAppList = true))
                })
        }

        composable<AppCategories> { backStackEntry ->
            val params: AppCategories = backStackEntry.toRoute()
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppCategories(params.fromDrawer))
            }
            val viewModel: AppCategoriesListViewModel = hiltViewModel(parentEntry)

            AppCategoriesListScreen(
                fromDrawer = params.fromDrawer ?: false,
                viewModel = viewModel,
                onFilterClick = {
                    navController.navigate(AppCategoriesFilter)
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onAddClick = {
                    navController.navigate(AppNewCategory)
                },
                onCategoryClick = { appCategoryGuideline ->
                    if (PermissionsManager.canViewModule(Module.AppCategory.View)) {
                        navController.navigate(
                            ViewAndUpdateAppGuidelineCategory(
                                appGuideLine = Json.encodeToString(
                                    AppGuidelineCategory.serializer(),
                                    appCategoryGuideline
                                )
                            )
                        )
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            )
        }

        dialog<AppCategoriesFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.previousBackStackEntry!!/*getBackStackEntry(AppCategories)*/
            }
            val viewModel: AppCategoriesListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: AppCategoriesFilterViewModel = hiltViewModel(parentEntry)
            val commonDataViewModel: CategoriesCommonDataViewModel = hiltViewModel(parentEntry)

            AppCategoriesFilterScreen(
                viewModel = filterViewModel,
                commonDataViewModel = commonDataViewModel,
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

        dialog<AppNewCategory>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.previousBackStackEntry!!
            }
            val commonDataViewModel: CategoriesCommonDataViewModel = hiltViewModel(parentEntry)
            val viewModel: AppCategoriesListViewModel = hiltViewModel(parentEntry)
//            val viewModel: AddAppCategoryViewModel = hiltViewModel(parentEntry)

            AddAppCategoryDialog(
                isUpdating = false,
                commonDataViewModel = commonDataViewModel,
                onBackClick = {
                    navController.popBackStack()
                }, onCreate = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                })
        }

        dialog<ViewAndUpdateAppGuidelineCategory>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.previousBackStackEntry!!
            }
            val commonDataViewModel: CategoriesCommonDataViewModel = hiltViewModel(parentEntry)
            val viewModel: AppCategoriesListViewModel = hiltViewModel(parentEntry)

            AddAppCategoryDialog(
                isUpdating = true,
                commonDataViewModel = commonDataViewModel,
                onBackClick = {
                    navController.popBackStack()
                }, onCreate = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                }, onUpdate = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                })
        }

        composable<UnacceptableIncidentSetting> { backStackEntry ->
            UnacceptableIncidentSettingScreen(onBackClick = {
                navController.popBackStack()
            })
        }

        composable<FilteredAppsList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)

            val args = backStackEntry.toRoute<FilteredAppsList>()
            val parentEntry2 = remember(backStackEntry) {
                val route = when {
                    args.userAppList == true -> FilteredAppsList(userAppList = true)
                    else -> FilteredAppsList(newAppList = true)
                }
                navController.getBackStackEntry(route)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry2)

            AppsListScreen(
                viewModel = viewModel,
                appCommonDataViewModel = appCommonDataViewModel,
                onFilterClick = {
                    if (args.newAppList == true) {
                        navController.navigate(FilteredAppsFilter(newAppList = true))
                    } else {
                        navController.navigate(FilteredAppsFilter(userAppList = true))
                    }
                },
                onAppClick = {
                    val canViewApp = if (args.userAppList == true) {
                        PermissionsManager.canViewModule(Module.UsersAssignedAppList.View)
                    } else {
                        PermissionsManager.canViewModule(Module.Apps.View)
                    }
                    if (canViewApp) {
                        appCommonDataViewModel.getUsersForFilters()
                        if (it.categorization?.otherDevice?.categoryName == "NewApp") {
                            navController.navigate(
                                EditApp(
                                    it.id ?: 0,
                                    isUnCategorizedApp = true,
                                    isFromNewAppSearch = true
                                )
                            )
                        } else {
                            navController.navigate(EditApp(it.id ?: 0, userAppList = true))
                        }
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                })
        }

        dialog<FilteredAppsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                try {
                    navController.getBackStackEntry(FilteredAppsList(userAppList = true))
                } catch (e: IllegalArgumentException) {
                    navController.getBackStackEntry(FilteredAppsList(newAppList = true))
                }
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: AppsFilterViewModel = hiltViewModel(parentEntry)

            AppsFilterScreen(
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

        composable<EditAppGroup> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)
            val viewModel: AppGroupsListViewModel = hiltViewModel(parentEntry)
            EditAppGroupScreen(
                viewModel = hiltViewModel(),
                appCommonDataViewModel,
                onGroupUpdate = {
                    viewModel.presetFilters()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<CheckApps> { backStackEntry ->

            CheckAppsScreen()
        }

        composable<AppUsageLengthPanel> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppUsageLengthPanel)
            }

            val viewModel: AppUsageLengthViewModel = hiltViewModel(parentEntry)

            AppUsageLengthScreen(
                viewModel = viewModel,
                onFilterClick = {
                    navController.navigate(AppUsageLengthPanelFilters)
                },
                onBackClick = {
                    navController.popBackStack()
                })
        }

        dialog<AppUsageLengthPanelFilters>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppUsageLengthPanel)
            }
            val viewModel: AppUsageLengthViewModel = hiltViewModel(parentEntry)

            AppUsageLengthFiltersScreen(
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

        composable<AppsInformationList> { backStackEntry ->
            val context = LocalContext.current
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsInformationList)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)
            val appCommonDataViewModel: AppCommonDataViewModel = hiltViewModel(parentEntry)

            AppsInformationListScreen(
                viewModel = viewModel,
                appCommonDataViewModel = appCommonDataViewModel,
                onFilterClick = {
                    navController.navigate(AppsInformationFilter)
                },
                onBackClick = {

                })
        }

        dialog<AppsInformationFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsInformationList)
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: AppsFilterViewModel = hiltViewModel(parentEntry)

            AppsFilterScreen(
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