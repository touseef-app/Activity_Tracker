package com.example.weatec.features.drawer.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.weatec.MainViewModel
import com.example.weatec.R
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.apps.navigation.AppCategories
import com.example.weatec.features.apps.navigation.AppsList
import com.example.weatec.features.apps.navigation.CheckApps
import com.example.weatec.features.categories.navigation.CategoriesList
import com.example.weatec.features.congregation_groups.navigation.CongregationDefaults
import com.example.weatec.features.congregation_groups.navigation.UserGroups
import com.example.weatec.features.contacts.navigation.ContactsList
import com.example.weatec.features.device_high_scoring.navigation.DevicesHighScoring
import com.example.weatec.features.incidents.navigation.CloseMultipleIncidents
import com.example.weatec.features.incidents.navigation.MyIncidentsList
import com.example.weatec.features.incidents.navigation.UnreviewedFlags
import com.example.weatec.features.installer_source.navigation.InstallerSource
import com.example.weatec.features.my_account.navigation.MyAccount
import com.example.weatec.features.my_account.navigation.UserDevicesCount
import com.example.weatec.features.reports.navigation.ReportTypesList
import com.example.weatec.features.roles.navigation.RolesList
import com.example.weatec.features.settings.navigation.ContactTypesList
import com.example.weatec.features.settings.navigation.HeaderLinksList
import com.example.weatec.features.settings.navigation.QuickScoreAdjustmentFlagsList
import com.example.weatec.features.settings.navigation.RefCategoryLevelsList
import com.example.weatec.features.settings.navigation.RefLevelsList
import com.example.weatec.features.settings.navigation.ScoreAdjustmentReasonsList
import com.example.weatec.features.settings.navigation.SettingsList
import com.example.weatec.features.system_rules.navigation.RulesList
import com.example.weatec.navigation.TabsNav
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.collections.plus
import kotlin.text.split

fun String.parseNavDestination(): String {
    return this.substringBeforeLast("$").substringBefore('@').split(".").last()
}

sealed class DrawerItem(val title: Int, @DrawableRes val icon: Int, val route: String) {
    object Dashboard : DrawerItem(
        R.string.home,
        R.drawable.drawer_dshboard,
        TabsNav.toString().parseNavDestination()
    )

    object MyIncidents : DrawerItem(
        R.string.my_incidents, R.drawable.drawer_incidents,
        MyIncidentsList.toString().parseNavDestination()
    )

    object Contacts : DrawerItem(
        R.string.contacts,
        R.drawable.drawer_contacts,
        ContactsList.toString().parseNavDestination()
    )

    object Apps : DrawerItem(
        R.string.apps,
        R.drawable.drawer_apps,
        AppsList.toString().parseNavDestination()
    )

    object Roles : DrawerItem(
        R.string.roles,
        R.drawable.ic_role_setting,
        RolesList.toString().parseNavDestination()
    )

    object MyAccount : DrawerItem(
        R.string.my_account,
        R.drawable.tab_my_account,
        com.example.weatec.features.my_account.navigation.MyAccount.toString().parseNavDestination()
    )

    object DeviceCount : DrawerItem(
        R.string.device_count,
        R.drawable.tab_devices,
        UserDevicesCount.toString().parseNavDestination()
    )

    object CheckApps : DrawerItem(
        R.string.check_apps,
        R.drawable.tab_devices,
        com.example.weatec.features.apps.navigation.CheckApps.toString().parseNavDestination()
    )

    object UnreviewedFlags : DrawerItem(
        R.string.unreviewed_flags_drawer,
        R.drawable.drawer_apps,
        com.example.weatec.features.incidents.navigation.UnreviewedFlags.toString()
            .parseNavDestination()
    )

    object Reports : DrawerItem(
        R.string.reports,
        R.drawable.drawer_apps,
        ReportTypesList.toString().parseNavDestination()
    )

    object AdminPanel : DrawerItem(
        R.string.admin_panel,
        R.drawable.ic_admin_panel,
        "AdminPanel",
    )

    object CongregationDefaults :
        DrawerItem(
            R.string.congregation_defaults,
            R.drawable.ic_congregation,
            com.example.weatec.features.congregation_groups.navigation.CongregationDefaults.toString()
                .parseNavDestination()
        )

    object InstallerSource :
        DrawerItem(
            R.string.installer_source,
            R.drawable.ic_tools,
            com.example.weatec.features.installer_source.navigation.InstallerSource.toString()
                .parseNavDestination()
        )

    object AppCategoriesList :
        DrawerItem(
            R.string.app_categories,
            R.drawable.drawer_apps,
            AppCategories.toString().parseNavDestination()
        )

    object CloseMultipleIncident :
        DrawerItem(
            R.string.close_multiple_incidents,
            R.drawable.ic_cross,
            CloseMultipleIncidents.toString().parseNavDestination()
        )

    object Categories :
        DrawerItem(
            R.string.categories,
            R.drawable.drawer_dshboard,
            CategoriesList.toString().parseNavDestination()
        )

    object Settings : DrawerItem(
        R.string.settings,
        R.drawable.ic_settings,
        "Settings",
    )

    object SystemSettings : DrawerItem(
        R.string.system_settings,
        R.drawable.ic_system_settings,
        SettingsList.toString().parseNavDestination(),
    )

    object RefLevels : DrawerItem(
        R.string.ref_levels,
        R.drawable.ic_flag,
        RefLevelsList.toString().parseNavDestination(),
    )

    object RefCategoryLevels : DrawerItem(
        R.string.ref_category_levels,
        R.drawable.ic_category_levels,
        RefCategoryLevelsList.toString().parseNavDestination(),
    )

    object ScoreAdjustmentReasons : DrawerItem(
        R.string.score_adjustment_reasons,
        R.drawable.ic_score_adjustment_reasons,
        ScoreAdjustmentReasonsList.toString().parseNavDestination(),
    )

    object SystemRules : DrawerItem(
        R.string.system_rules,
        R.drawable.ic_system_rules,
        RulesList.toString().parseNavDestination(),
    )

    object UserGroups : DrawerItem(
        R.string.user_groups,
        R.drawable.ic_user_groups,
        com.example.weatec.features.congregation_groups.navigation.UserGroups.toString().parseNavDestination(),
    )

    object ContactTypes : DrawerItem(
        R.string.contact_types,
        R.drawable.tab_my_account,
        ContactTypesList.toString().parseNavDestination(),
    )

    object HeaderLinks : DrawerItem(
        R.string.header_quick_links,
        R.drawable.ic_link,
        HeaderLinksList.toString().parseNavDestination(),
    )

    object ScoreAdjustmentFlags : DrawerItem(
        R.string.quick_score_adjustments,
        R.drawable.ic_score_flag,
        QuickScoreAdjustmentFlagsList.toString().parseNavDestination(),
    )

    object DevicesHighScoring : DrawerItem(
        R.string.devices_high_scoring,
        R.drawable.ic_user_devices,
        com.example.weatec.features.device_high_scoring.navigation.DevicesHighScoring.toString().parseNavDestination(),
    )

    object Logout : DrawerItem(R.string.logout, R.drawable.drawer_logout, "Logout")
}

@Composable
fun Drawer(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    content: @Composable () -> Unit
) {

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }

    val drawerItems = listOf(
        DrawerItem.Dashboard,
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.UnreviewedFlags.List)) DrawerItem.UnreviewedFlags else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.MyIncidents.List)) DrawerItem.MyIncidents else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Contacts.List)) DrawerItem.Contacts else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Apps.List)) DrawerItem.Apps else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Reports.List)) DrawerItem.Reports else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Dashboard.List) && PermissionsManager.canViewModule(
                Module.MyAccount.List
            )
        ) DrawerItem.MyAccount else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.DeviceCount.List)) DrawerItem.DeviceCount else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.CheckApps.List)) DrawerItem.CheckApps else null
    ) + listOf(
        DrawerItem.Logout
    )

    val adminPanelItems = listOf<DrawerItem>(
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.DevicesHighScoring.List)) DrawerItem.DevicesHighScoring else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.CongregationDefaults.List)) DrawerItem.CongregationDefaults else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Groups.List)) DrawerItem.UserGroups else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.InstallerSource.List)) DrawerItem.InstallerSource else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.AppCategory.List)) DrawerItem.AppCategoriesList else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.CloseMultipleIncidents.List)) DrawerItem.CloseMultipleIncident else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Categories.List)) DrawerItem.Categories else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Rules.List)) DrawerItem.SystemRules else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Roles.List)) DrawerItem.Roles else null
    )

    val settingsItems = listOf<DrawerItem>(
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.SystemSettings.List)) DrawerItem.SystemSettings else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.RefLevels.List)) DrawerItem.RefLevels else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.RefCategoryLevels.List)) DrawerItem.RefCategoryLevels else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.ScoreAdjustmentReasons.List)) DrawerItem.ScoreAdjustmentReasons else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.ContactTypes.List)) DrawerItem.ContactTypes else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.HeaderQuickLinks.List)) DrawerItem.HeaderLinks else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.QuickScoreAdjustments.List)) DrawerItem.ScoreAdjustmentFlags else null
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""
    val selectedItemIndex = currentRoute.toString().split(".").last().substringBeforeLast('?')
//        drawerItems.indexOfFirst {
//        currentRoute.contains(
//            it.route.substringAfterLast('$').substringBefore('@')
//        )
//    }

    CompositionLocalProvider(LocalDrawerController provides drawerController) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = {
                            scope.launch { drawerState.close() }
                        })
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(end = 80.dp)
                    ) {
                        ModalDrawerSheet(drawerState, Modifier.fillMaxHeight()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                Image(
                                    painterResource(R.drawable.logo_drawer),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .height(76.dp)
                                        .fillMaxWidth(),
                                    contentScale = ContentScale.FillHeight
                                )

                                drawerItems.forEachIndexed { index, item ->
                                    NavigationDrawerItem(
                                        item,
                                        item.route == selectedItemIndex
                                    ) {
                                        onDrawerItemSelection(
                                            drawerItems[index],
                                            navController,
                                            mainViewModel,
                                            drawerState,
                                            scope
                                        )
                                    }
                                }
                                if (PermissionsManager.canViewModule(Module.AdminPanel.List)) {

                                    NavigationDrawerSectionItem(DrawerItem.AdminPanel)

                                    adminPanelItems.forEachIndexed { subIndex, subItem ->
                                        NavigationDrawerItem(
                                            subItem,
                                            subItem.route == selectedItemIndex,
                                        ) {
                                            onDrawerItemSelection(
                                                adminPanelItems[subIndex],
                                                navController,
                                                mainViewModel,
                                                drawerState,
                                                scope
                                            )
                                        }
                                    }
                                }

                                if (PermissionsManager.canViewModule(Module.Settings.List)) {
                                    NavigationDrawerSectionItem(DrawerItem.Settings)
                                    settingsItems.forEachIndexed { subIndex, subItem ->
                                        NavigationDrawerItem(
                                            subItem,
                                            subItem.route == selectedItemIndex,
                                        ) {
                                            onDrawerItemSelection(
                                                settingsItems[subIndex],
                                                navController,
                                                mainViewModel,
                                                drawerState,
                                                scope
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(20.dp))
                            }
                        }
                    }
                }
            },
            gesturesEnabled = false,
            content = content
        )
    }
}

private fun onDrawerItemSelection(
    item: DrawerItem,
    navController: NavHostController,
    mainViewModel: MainViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope
) {
    when (item) {
        DrawerItem.Dashboard -> {
            navController.navigate(TabsNav) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.Contacts -> {
            navController.navigate(ContactsList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.MyIncidents -> {
            navController.navigate(MyIncidentsList(AppState.currentUser.value?.userId)) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.Apps -> {
            navController.navigate(AppsList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.Roles -> {
            navController.navigate(RolesList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.MyAccount -> {
            navController.navigate(MyAccount) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.DeviceCount -> {
            navController.navigate(UserDevicesCount) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.CheckApps -> {
            navController.navigate(CheckApps) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.UnreviewedFlags -> {
            navController.navigate(UnreviewedFlags) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.CongregationDefaults -> {
            navController.navigate(
                CongregationDefaults
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.UserGroups -> {
            navController.navigate(
                UserGroups
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.InstallerSource -> {
            navController.navigate(
                InstallerSource
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.AppCategoriesList -> {
            navController.navigate(
                AppCategories(fromDrawer = true)
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.CloseMultipleIncident -> {
            navController.navigate(
                CloseMultipleIncidents
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.Categories -> {
            navController.navigate(
                CategoriesList
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.SystemSettings -> {
            navController.navigate(
                SettingsList
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.RefLevels -> {
            navController.navigate(
                RefLevelsList
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.RefCategoryLevels -> {
            navController.navigate(
                RefCategoryLevelsList
            ) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.Reports -> {
            navController.navigate(ReportTypesList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.ScoreAdjustmentReasons -> {
            navController.navigate(ScoreAdjustmentReasonsList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.SystemRules -> {
            navController.navigate(RulesList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.ContactTypes -> {
            navController.navigate(ContactTypesList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.HeaderLinks -> {
            navController.navigate(HeaderLinksList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.ScoreAdjustmentFlags -> {
            navController.navigate(QuickScoreAdjustmentFlagsList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.DevicesHighScoring -> {
            navController.navigate(DevicesHighScoring) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.Logout -> {
            mainViewModel.logOutUser()
        }

        else -> {
            return
        }
    }
    scope.launch { drawerState.close() }
}

@Composable
private fun NavigationDrawerItem(
    item: DrawerItem, selected: Boolean,
    onItemSelected: () -> Unit
) {
    CustomElevatedCard(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        NavigationDrawerItem(
            label = { Text(stringResource(item.title)) },
            selected = selected,
            icon = {
                Icon(
                    painterResource(item.icon),
                    contentDescription = null,
                    modifier = Modifier
                        .width(20.dp)
                        .height(20.dp)
                )
            },
            shape = RectangleShape,
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                unselectedContainerColor = MaterialTheme.colorScheme.surface,
                selectedIconColor = Color.White,
                unselectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = Color.White
            ),
            onClick = { onItemSelected() },
        )
    }
}

@Composable
private fun NavigationDrawerSectionItem(item: DrawerItem) {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(item.icon),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(item.title),
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

class DrawerController(
    private val drawerState: DrawerState,
    private val scope: CoroutineScope
) {
    fun open() {
        scope.launch { drawerState.open() }
    }

    fun close() {
        scope.launch { drawerState.close() }
    }
}

val LocalDrawerController = staticCompositionLocalOf<DrawerController> {
    error("No DrawerController provided")
}