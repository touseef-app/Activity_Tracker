package com.example.weatec.features.apps.navigation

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
import com.example.weatec.R
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.presentation.app_categories.CategoriesCommonDataViewModel
import com.example.weatec.features.apps.presentation.app_categories.app_categories_filter_screen.AppCategoriesFilterScreen
import com.example.weatec.features.apps.presentation.app_categories.app_categories_filter_screen.AppCategoriesFilterViewModel
import com.example.weatec.features.apps.presentation.app_categories.app_categories_list.AppCategoriesListScreen
import com.example.weatec.features.apps.presentation.app_categories.app_categories_list.AppCategoriesListViewModel
import com.example.weatec.features.apps.presentation.app_categories.add_app_categories_dialog.AddAppCategoryDialog
import com.example.weatec.features.apps.presentation.app_groups.app_groups_list.AppGroupsListScreen
import com.example.weatec.features.apps.presentation.app_groups.app_groups_list.AppGroupsListViewModel
import com.example.weatec.features.apps.presentation.app_groups.edit_app_group.EditAppGroupScreen
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppGroupsFilterScreen
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppsFilterScreen
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppsFilterViewModel
import com.example.weatec.features.apps.presentation.apps_list_screen.AppsListScreen
import com.example.weatec.features.apps.presentation.apps_list_screen.AppsListViewModel
import com.example.weatec.features.apps.presentation.check_apps.CheckAppsScreen
import com.example.weatec.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.example.weatec.features.apps.presentation.edit_app_screen.EditAppScreen
import com.example.weatec.features.apps.presentation.unacceptable_incident_setting.UnacceptableIncidentSettingScreen
import com.example.weatec.features.settings.navigation.EditSettingDetails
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
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)

            AppsListScreen(
                viewModel = viewModel,
                commonDataViewModel = commonDataViewModel,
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
                        navController.navigate(EditApp(it.id ?: 0))
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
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
                    commonDataViewModel.getUsersForFilters()
                    navController.navigate(UserAppsList(userAppList = true))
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
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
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

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            val listViewModel: AppsListViewModel = hiltViewModel(parentEntry)

            EditAppScreen(viewModel = hiltViewModel(), commonDataViewModel, onBackClick = {
                navController.popBackStack()
            }, onAppDelete = { app ->
                navController.popBackStack()
                listViewModel.appDeleted(app.id ?: -1)
            }, onAppUpdate = {
                listViewModel.presetFilters()
                navController.popBackStack()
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
                onCategoryClick = {
                    if (PermissionsManager.canViewModule(Module.AppCategory.View)) {
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
                onUpdateClick = { appCategoryGuideline ->

                    if (PermissionsManager.canViewModule(Module.AppCategory.Update)) {
                        navController.navigate(UpdateAppGuidelineCategory(appGuideLine = Json.encodeToString(AppGuidelineCategory.serializer(), appCategoryGuideline)))
                    } else {
                        Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                },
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

        dialog<UpdateAppGuidelineCategory>(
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

        composable<UserAppsList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppsGraph)
            }
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)

            val parentEntry2 = remember(backStackEntry) {
                navController.getBackStackEntry(UserAppsList(userAppList = true))
            }
            val viewModel: AppsListViewModel = hiltViewModel(parentEntry2)

            AppsListScreen(
                viewModel = viewModel,
                commonDataViewModel = commonDataViewModel,
                onFilterClick = {
                    navController.navigate(UserAppsFilter(userAppList = true))
                },
                onAppClick = {
                    commonDataViewModel.getUsersForFilters()
                    navController.navigate(EditApp(it.id ?: 0, userAppList = true))
                },
                onBackClick = {
                    navController.popBackStack()
                })
        }

        dialog<UserAppsFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(UserAppsList(userAppList = true))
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
            val commonDataViewModel: CommonDataViewModel = hiltViewModel(parentEntry)
            val viewModel: AppGroupsListViewModel = hiltViewModel(parentEntry)
            EditAppGroupScreen(
                viewModel = hiltViewModel(),
                commonDataViewModel,
                onGroupUpdate = {
                    viewModel.resetList()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<CheckApps> { backStackEntry ->

            CheckAppsScreen()
        }

    }

}