package com.weatec.weatecportalv3.features.drawer.presentation

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.weatec.weatecportalv3.BuildConfig
import com.weatec.weatecportalv3.MainViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.InitialsAvatar
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.features.apps.navigation.AppCategories
import com.weatec.weatecportalv3.features.apps.navigation.AppsInformationList
import com.weatec.weatecportalv3.features.apps.navigation.AppsList
import com.weatec.weatecportalv3.features.apps.navigation.CheckApps
import com.weatec.weatecportalv3.features.apps.navigation.EditApp
import com.weatec.weatecportalv3.features.categories.navigation.CategoriesList
import com.weatec.weatecportalv3.features.congregation_groups.navigation.CongregationDefaults
import com.weatec.weatecportalv3.features.congregation_groups.navigation.UserGroups
import com.weatec.weatecportalv3.features.contacts.navigation.ContactsList
import com.weatec.weatecportalv3.features.device_high_scoring.navigation.DevicesHighScoring
import com.weatec.weatecportalv3.features.email_templates.navigation.EmailTemplates
import com.weatec.weatecportalv3.features.incidents.navigation.CloseMultipleIncidents
import com.weatec.weatecportalv3.features.incidents.navigation.MyIncidentsList
import com.weatec.weatecportalv3.features.incidents.navigation.UnreviewedFlags
import com.weatec.weatecportalv3.features.installer_source.navigation.InstallerSource
import com.weatec.weatecportalv3.features.my_account.navigation.MyAccount
import com.weatec.weatecportalv3.features.my_account.navigation.UserDevicesCount
import com.weatec.weatecportalv3.features.reports.navigation.ReportTypesList
import com.weatec.weatecportalv3.features.roles.navigation.RolesList
import com.weatec.weatecportalv3.features.scoring_dashboard.navigation.ScoringDashboard
import com.weatec.weatecportalv3.features.settings.navigation.ContactTypesList
import com.weatec.weatecportalv3.features.settings.navigation.HeaderLinksList
import com.weatec.weatecportalv3.features.settings.navigation.QuickScoreAdjustmentFlagsList
import com.weatec.weatecportalv3.features.settings.navigation.RefCategoryLevelsList
import com.weatec.weatecportalv3.features.settings.navigation.RefLevelsList
import com.weatec.weatecportalv3.features.settings.navigation.ScoreAdjustmentReasonsList
import com.weatec.weatecportalv3.features.settings.navigation.SettingsList
import com.weatec.weatecportalv3.features.settings.presentation.header_quick_links.header_links_list.HeaderLinksListViewModel
import com.weatec.weatecportalv3.features.system_rules.navigation.RulesList
import com.weatec.weatecportalv3.navigation.TabsNav
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.features.email_templates.navigation.EmailHistoryList
import com.weatec.weatecportalv3.features.sms_history.navigation.SmsHistoryList

//fun String.parseNavDestination(): String {
//    return this.substringBeforeLast("$").substringBefore('@').split(".").last()
//}

sealed class DrawerItem(val title: Int, @param:DrawableRes val icon: Int, val route: String) {
    object Dashboard : DrawerItem(
        R.string.home, R.drawable.drawer_dshboard,
//        TabsNav.toString().parseNavDestination()
        "TabsNav"
    )

    object MyIncidents : DrawerItem(
        R.string.my_incidents, R.drawable.drawer_incidents,
//        MyIncidentsList.toString().parseNavDestination()
        "MyIncidentsList"
    )

    object Contacts : DrawerItem(
        R.string.contacts, R.drawable.drawer_contacts,
//        ContactsList.toString().parseNavDestination()
        "ContactsList"
    )

    object Apps : DrawerItem(
        R.string.apps, R.drawable.drawer_apps,
//        AppsList.toString().parseNavDestination()
        "AppsList"
    )

    object Roles : DrawerItem(
        R.string.roles, R.drawable.ic_role_setting,
//        RolesList.toString().parseNavDestination()
        "RolesList"
    )

    object MyAccount : DrawerItem(
        R.string.my_account, R.drawable.tab_my_account,
//        com.example.weatec.features.my_account.navigation.MyAccount.toString().parseNavDestination()
        "MyAccount"
    )

    object DeviceCount : DrawerItem(
        R.string.device_count, R.drawable.tab_devices,
//        UserDevicesCount.toString().parseNavDestination()
        "UserDevicesCount"
    )

    object CheckApps : DrawerItem(
        R.string.check_apps, R.drawable.tab_devices,
//        com.example.weatec.features.apps.navigation.CheckApps.toString().parseNavDestination()
        "CheckApps"
    )

    object UnreviewedFlags : DrawerItem(
        R.string.unreviewed_flags_drawer, R.drawable.drawer_apps,
//        com.example.weatec.features.incidents.navigation.UnreviewedFlags.toString()
//            .parseNavDestination()
        "UnreviewedFlags"
    )

    object Reports : DrawerItem(
        R.string.reports, R.drawable.drawer_apps,
//        ReportTypesList.toString().parseNavDestination()
        "ReportTypesList"
    )

    object AdminPanel : DrawerItem(
        R.string.admin_panel,
        R.drawable.ic_admin_panel,
        "AdminPanel",
    )

    object CongregationDefaults : DrawerItem(
        R.string.congregation_defaults, R.drawable.ic_congregation,
//            com.example.weatec.features.congregation_groups.navigation.CongregationDefaults.toString()
//                .parseNavDestination()
        "CongregationDefaults"
    )

    object InstallerSource : DrawerItem(
        R.string.installer_source, R.drawable.ic_tools,
//            com.example.weatec.features.installer_source.navigation.InstallerSource.toString()
//                .parseNavDestination()
        "InstallerSource"
    )

    object AppCategoriesList : DrawerItem(
        R.string.app_categories, R.drawable.drawer_apps,
//            AppCategories.toString().parseNavDestination()
        "AppCategories"
    )

    object CloseMultipleIncident : DrawerItem(
        R.string.close_multiple_incidents, R.drawable.ic_cross,
//            CloseMultipleIncidents.toString().parseNavDestination()
        "CloseMultipleIncidents"
    )

    object Categories : DrawerItem(
        R.string.categories, R.drawable.drawer_dshboard,
//            CategoriesList.toString().parseNavDestination()
        "CategoriesList"
    )

    object Settings : DrawerItem(
        R.string.settings,
        R.drawable.ic_settings,
        "Settings",
    )

    object SystemSettings : DrawerItem(
        R.string.system_settings, R.drawable.ic_system_settings,
//        SettingsList.toString().parseNavDestination(),
        "SettingsList"
    )

    object RefLevels : DrawerItem(
        R.string.ref_levels, R.drawable.ic_flag,
//        RefLevelsList.toString().parseNavDestination(),
        "RefLevelsList"
    )

    object RefCategoryLevels : DrawerItem(
        R.string.ref_category_levels, R.drawable.ic_category_levels,
//        RefCategoryLevelsList.toString().parseNavDestination(),
        "RefCategoryLevelsList"
    )

    object ScoreAdjustmentReasons : DrawerItem(
        R.string.score_adjustment_reasons, R.drawable.ic_score_adjustment_reasons,
//        ScoreAdjustmentReasonsList.toString().parseNavDestination(),
        "ScoreAdjustmentReasonsList"
    )

    object SystemRules : DrawerItem(
        R.string.system_rules, R.drawable.ic_system_rules,
//        RulesList.toString().parseNavDestination(),
        "RulesList"
    )

    object UserGroups : DrawerItem(
        R.string.user_groups, R.drawable.ic_user_groups,
//        com.example.weatec.features.congregation_groups.navigation.UserGroups.toString().parseNavDestination(),
        "UserGroups"
    )

    object ContactTypes : DrawerItem(
        R.string.contact_types, R.drawable.tab_my_account,
//        ContactTypesList.toString().parseNavDestination(),
        "ContactTypesList"
    )

    object HeaderLinks : DrawerItem(
        R.string.header_quick_links, R.drawable.ic_link,
//        HeaderLinksList.toString().parseNavDestination(),
        "HeaderLinksList"
    )

    object ScoreAdjustmentFlags : DrawerItem(
        R.string.quick_score_adjustments, R.drawable.ic_score_flag,
//        QuickScoreAdjustmentFlagsList.toString().parseNavDestination(),
        "QuickScoreAdjustmentFlagsList"
    )

//    object DevicesHighScoring : DrawerItem(
//        R.string.devices_high_scoring, R.drawable.ic_user_devices,
////        com.example.weatec.features.device_high_scoring.navigation.DevicesHighScoring.toString().parseNavDestination(),
//        "DevicesHighScoring"
//    )

    object ScoringDashboard : DrawerItem(
        R.string.scoring_dashboard, R.drawable.ic_scoring_dash,
//                com.example.weatec.features.scoring_dashboard.navigation.ScoringDashboard.toString().parseNavDestination(),
        "ScoringDashboard"
    )

    object EmailTemplates : DrawerItem(
        R.string.email_templates, R.drawable.ic_email_templates,
//                com.example.weatec.features.scoring_dashboard.navigation.ScoringDashboard.toString().parseNavDestination(),
        "EmailTemplates"
    )
    object EmailHistory : DrawerItem(
        R.string.email_history, R.drawable.ic_email_templates,
        "EmailHistory"
    )

    object SmsHistory : DrawerItem(
        R.string.sms_history, R.drawable.ic_email_templates,
        "SmsHistory"
    )

    object AppInformation : DrawerItem(
        R.string.app_information, R.drawable.ic_drawer_app_info,
//                com.example.weatec.features.scoring_dashboard.navigation.ScoringDashboard.toString().parseNavDestination(),
        "AppsInformationList"
    )

    object CategorizeNewApp : DrawerItem(
        R.string.cat_new_app, R.drawable.ic_drawer_cat_new,
//                com.example.weatec.features.scoring_dashboard.navigation.ScoringDashboard.toString().parseNavDestination(),
        "EditApp"
    )


    object Logout : DrawerItem(R.string.logout, R.drawable.drawer_logout, "Logout")
}

fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }

@Composable
fun Drawer(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    headerQuickLicks: HeaderLinksListViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {

    // Collect the pre-calculated lists from the ViewModel
    val drawerItems by mainViewModel.drawerItems.collectAsState()
    val adminPanelItems by mainViewModel.adminPanelItems.collectAsState()
    val settingsItems by mainViewModel.settingsItems.collectAsState()
    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val showLogoutDialog = remember { mutableStateOf(false) }

    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }


    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""
    val selectedItemIndex = currentRoute.toString().split(".").last().substringBeforeLast('?')
    val selectedSection = remember { mutableStateOf<DrawerItem?>(null) }
    var showSubMenu by remember { mutableStateOf(false) }
    val itemSelectedFromMain = drawerItems.firstOrNull { it.route == selectedItemIndex }
    val scrollState = rememberScrollState()
    val isDarkTheme = isSystemInDarkTheme()
//        drawerItems.indexOfFirst {
//        currentRoute.contains(
//            it.route.substringAfterLast('$').substringBefore('@')
//        )
//    }

    if (showLogoutDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "Do you want to logout?",
            actionTitle = "Logout",
            cancelTitle = "Cancel",
            onAction = {
                showLogoutDialog.value = false
                onDrawerItemSelection(
                    DrawerItem.Logout,
                    navController,
                    mainViewModel,
                    drawerState,
                    scope
                )
            },
            onCancel = {
                showLogoutDialog.value = false
            }
        )
    }

    CompositionLocalProvider(LocalDrawerController provides drawerController) {
        ModalNavigationDrawer(
            drawerState = drawerState, drawerContent = {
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
                            .padding(end = 170.dp)
                    ) {
                        ModalDrawerSheet(drawerState, Modifier.fillMaxHeight()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBorder(
                                        SideBorder.BOTTOM, LocalColors.current.horizontalDivider
                                    ), horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painterResource(if (isDarkTheme) R.drawable.logo_drawer_dark else R.drawable.logo_drawer),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .height(76.dp)
                                        .padding(horizontal = 12.dp)
                                        .fillMaxWidth()
                                        .clickable(
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() },
                                            onClick = {
                                                selectedSection.value = null
                                                showSubMenu = false
                                                onDrawerItemSelection(
                                                    drawerItems[0],
                                                    navController,
                                                    mainViewModel,
                                                    drawerState,
                                                    scope,
                                                    true
                                                )
                                            }),
                                    contentScale = ContentScale.Fit
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    InitialsAvatar("Admin")
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            (AppState.currentUser.value?.name
                                                ?: "Admin").capitalizeWords()
                                        )
                                        Text(
                                            AppState.currentUser.value?.email ?: "",
                                            style = TextStyle(
                                                fontSize = 12.sp,
                                                color = LocalColors.current.textFieldHint
                                            )
                                        )
                                    }
                                    if (PermissionsManager.canViewModule(Module.HeaderQuickLinks.DisplayInHeader)) {
                                        HeaderLinksMenu(headerQuickLicks) {
                                            it?.let {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    it.toUri()
                                                )
                                                context.startActivity(intent)
                                            }
                                            scope.launch { drawerState.close() }
                                        }
                                    }
                                }
                            }
//                            Spacer(modifier = Modifier.height(20.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(scrollState),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                AnimatedContent(
                                    targetState = showSubMenu, transitionSpec = {
                                        if (targetState) {
                                            slideIntoContainer(
                                                AnimatedContentTransitionScope.SlideDirection.Left
                                            ) togetherWith slideOutOfContainer(
                                                AnimatedContentTransitionScope.SlideDirection.Left
                                            )
                                        } else {
                                            slideIntoContainer(
                                                AnimatedContentTransitionScope.SlideDirection.Right
                                            ) togetherWith slideOutOfContainer(
                                                AnimatedContentTransitionScope.SlideDirection.Right
                                            )
                                        }
                                    }, label = "SlideSwap"
                                ) { target ->
                                    if (target) {
                                        Column {
                                            if (selectedSection.value != null) {
                                                NavigationDrawerSectionItem(
                                                    selectedSection.value!!, {
                                                        selectedSection.value = null
                                                        showSubMenu = false
                                                        if (itemSelectedFromMain == null) {
                                                            onDrawerItemSelection(
                                                                drawerItems[0],
                                                                navController,
                                                                mainViewModel,
                                                                drawerState,
                                                                scope,
                                                                false
                                                            )
                                                        }
                                                    })
                                            }

                                            val items =
                                                if (selectedSection.value?.title == DrawerItem.AdminPanel.title) adminPanelItems else settingsItems
                                            items.forEachIndexed { subIndex, subItem ->
                                                NavigationDrawerItem(
                                                    subItem,
                                                    subItem.route == selectedItemIndex,
                                                ) {
                                                    onDrawerItemSelection(
                                                        items[subIndex],
                                                        navController,
                                                        mainViewModel,
                                                        drawerState,
                                                        scope
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.height(20.dp))
                                        }
                                    } else {
                                        Column {
                                            drawerItems.forEachIndexed { index, item ->
                                                NavigationDrawerItem(
                                                    item, item.route == selectedItemIndex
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

                                            if (PermissionsManager.canViewModule(Module.Settings.List)) {
                                                NavigationDrawerItem(DrawerItem.Settings, false, {
                                                    selectedSection.value = DrawerItem.Settings
                                                    showSubMenu = true
                                                    if (itemSelectedFromMain != null) {
                                                        onDrawerItemSelection(
                                                            settingsItems[0],
                                                            navController,
                                                            mainViewModel,
                                                            drawerState,
                                                            scope,
                                                            false
                                                        )
                                                    }
                                                    scope.launch {
                                                        scrollState.scrollTo(0)
                                                    }
                                                })
                                            }

                                            if (PermissionsManager.canViewModule(Module.AdminPanel.List)) {
                                                NavigationDrawerItem(DrawerItem.AdminPanel, false, {
                                                    selectedSection.value = DrawerItem.AdminPanel
                                                    showSubMenu = true
                                                    if (itemSelectedFromMain != null) {
                                                        onDrawerItemSelection(
                                                            adminPanelItems[0],
                                                            navController,
                                                            mainViewModel,
                                                            drawerState,
                                                            scope,
                                                            false
                                                        )
                                                    }
                                                    scope.launch {
                                                        scrollState.scrollTo(0)
                                                    }
                                                })
                                            }

                                            Spacer(Modifier.height(20.dp))
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBorder(
                                        SideBorder.TOP, LocalColors.current.horizontalDivider
                                    )
                                    .padding(bottom = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                NavigationDrawerItem(
                                    label = { Text(stringResource(DrawerItem.Logout.title)) },
                                    selected = false,
                                    icon = {
                                        Icon(
                                            painterResource(DrawerItem.Logout.icon),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height(20.dp)
                                        )
                                    },
                                    shape = RectangleShape,
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = Color.Transparent,
                                        unselectedContainerColor = Color.Transparent,//MaterialTheme.colorScheme.surface,
                                        selectedIconColor = LocalColors.current.textFieldHint,
                                        unselectedIconColor = LocalColors.current.textFieldHint,
                                        selectedTextColor = LocalColors.current.textFieldHint,
                                        unselectedTextColor = LocalColors.current.textFieldHint
                                    ),
                                    onClick = {
                                        showLogoutDialog.value = true
                                    },
                                )

                                Text(
                                    text = "App Version: ${BuildConfig.VERSION_NAME} ${if (BuildConfig.FLAVOR == "staging") " (Staging)" else ""}",
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        color = LocalColors.current.textFieldHint
                                    )
                                )
                            }
                        }
                    }
                }
            }, gesturesEnabled = false, content = content
        )
    }
}

fun onDrawerItemSelection(
    item: DrawerItem,
    navController: NavHostController,
    mainViewModel: MainViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope,
    closeDrawer: Boolean = true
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

        DrawerItem.ScoringDashboard -> {
            navController.navigate(ScoringDashboard) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }


//        DrawerItem.DevicesHighScoring -> {
//            navController.navigate(DevicesHighScoring) {
//                popUpTo(navController.graph.startDestinationId) {
//                    saveState = true
//                }
//                launchSingleTop = true
//                restoreState = true
//            }
//        }

        DrawerItem.EmailTemplates -> {
            navController.navigate(EmailTemplates) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.EmailHistory -> {
            navController.navigate(EmailHistoryList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.SmsHistory -> {
            navController.navigate(SmsHistoryList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.AppInformation -> {
            navController.navigate(AppsInformationList) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        DrawerItem.CategorizeNewApp -> {
            navController.navigate(EditApp(null, fromDrawer = true)) {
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
    if (closeDrawer) {
        scope.launch { drawerState.close() }
    }
}

@Composable
private fun NavigationDrawerItem(
    item: DrawerItem, selected: Boolean, onItemSelected: () -> Unit
) {
//    CustomElevatedCard(
//        modifier = Modifier//.padding(horizontal = 20.dp)
//    ) {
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
            unselectedContainerColor = Color.Transparent,//MaterialTheme.colorScheme.surface,
            selectedIconColor = Color.White,
            unselectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = Color.White
        ),
        onClick = { onItemSelected() },
    )
//    }
}

@Composable
private fun NavigationDrawerSectionItem(item: DrawerItem, onItemSelected: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(start = 16.dp, end = 20.dp),
//            .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onItemSelected, modifier = Modifier.size(20.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            stringResource(item.title), style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
fun HeaderLinksMenu(
    headerQuickLicks: HeaderLinksListViewModel,
    onOpenLink: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isDarkTheme = isSystemInDarkTheme()

    Box {

        IconButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                )
                .size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QuestionMark,
                contentDescription = "Favorite",
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = if (isDarkTheme) MenuDefaults.containerColor else MaterialTheme.colorScheme.background
        ) {
            val listData = headerQuickLicks.listData.value
            listData.forEach { link ->
                DropdownMenuItem(
                    text = { Text(link.linkTx ?: "") },
                    onClick = {
                        expanded = false
                        onOpenLink(link.linkUrl)
                    }
                )
            }
        }
    }
}

class DrawerController(
    private val drawerState: DrawerState, private val scope: CoroutineScope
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