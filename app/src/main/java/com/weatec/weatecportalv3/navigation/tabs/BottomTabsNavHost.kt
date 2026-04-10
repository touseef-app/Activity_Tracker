package com.weatec.weatecportalv3.navigation.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import com.weatec.weatecportalv3.features.users.data.UserType
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.dashboard.navigation.DashboardGraph
import com.weatec.weatecportalv3.features.my_account.navigation.MyAccountGraph
import com.weatec.weatecportalv3.features.dashboard.navigation.dashboardTabNavGraph
import com.weatec.weatecportalv3.features.devices.navigation.devicesTabNavGraph
import com.weatec.weatecportalv3.features.incidents.navigation.incidentsTabNavGraph
import com.weatec.weatecportalv3.features.my_account.navigation.myAccountNavGraph
import com.weatec.weatecportalv3.features.usage_record.navigation.usageRecordTabNavGraph
import com.weatec.weatecportalv3.features.users.navigation.usersTabNavGraph
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun BottomTabsNavigation(tabsNavController: NavHostController, rootController: NavHostController) {


    val layoutDirection = LocalLayoutDirection.current
    val insets = WindowInsets.navigationBars.asPaddingValues()
    Scaffold(
        modifier = Modifier.consumeWindowInsets(insets),
        bottomBar = {
            BottomNavigationBar(tabsNavController)
        },
        content = { padding ->
            Box(
                modifier = Modifier
                    .padding(start = padding.calculateLeftPadding(layoutDirection))
                    .padding(end = padding.calculateRightPadding(layoutDirection))
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                NavHost(
                    navController = tabsNavController,
                    startDestination = if (PermissionsManager.canViewModule(Module.Dashboard.List)) DashboardGraph else MyAccountGraph,
                ) {
                    // All tab-related graphs are directly in this NavHost.
                    if (PermissionsManager.canViewModule(Module.Dashboard.List)) {
                        dashboardTabNavGraph(rootController, tabsNavController)
                    } else {
                        myAccountNavGraph(rootController)
                    }
                    incidentsTabNavGraph(rootController, tabsNavController)
                    usageRecordTabNavGraph(rootController, tabsNavController)
                    devicesTabNavGraph(rootController, tabsNavController)
                    usersTabNavGraph(rootController, tabsNavController)
                }

//                Navigation(rootController, tabsNavController)
            }
        },
    )
}

/*@Composable
private fun Navigation(rootController: NavHostController, navController: NavHostController) {


    NavHost(
        navController = navController,
        startDestination = if (PermissionsManager.canViewModule(Module.Dashboard.List)) DashboardGraph else MyAccountGraph,
    ) {
        if (PermissionsManager.canViewModule(Module.Dashboard.List)) {
            dashboardTabNavGraph(rootController, navController)
        } else {
            myAccountNavGraph(rootController)
        }

        incidentsTabNavGraph(rootController, navController)

        usageRecordTabNavGraph(rootController, navController)

        devicesTabNavGraph(rootController, navController)

        usersTabNavGraph(rootController, navController)

    }
}*/

@Composable
private fun BottomNavigationBar(navController: NavController) {
    val appState = AppState.currentUser.collectAsState()
    val items = if (appState.value?.role == UserType.USER.label) {
        listOfNotNull(
            BottomScreens.Usage,
            if (PermissionsManager.canViewModule(Module.Dashboard.List)) BottomScreens.Dashboard
            else if (PermissionsManager.canViewModule(Module.MyAccount.List)) BottomScreens.MyAccount
            else null,
            BottomScreens.Devices
        )
    } else listOf(
        BottomScreens.Usage, BottomScreens.LocalIncidents
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Dashboard.List)) BottomScreens.Dashboard else {
            if (PermissionsManager.canViewModule(Module.MyAccount.List)) BottomScreens.MyAccount else null
        }
    ) + listOf(
        BottomScreens.Devices, BottomScreens.Users
    )
    Box(
        modifier = Modifier
            .height(100.dp)
            .fillMaxWidth()
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .shadow(20.dp)
                .background(MaterialTheme.colorScheme.primary)
                .align(Alignment.BottomCenter),
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            items.forEach { item ->
                val isSelected =
                    currentDestination?.hierarchy?.any { it.route == item.route::class.qualifiedName } == true
                NavigationBarItem(
                    icon = {
                    Icon(
                        painterResource(id = item.icon),
                        contentDescription = item.name,
                        modifier = Modifier.size(24.dp)
                    )
                }, label = {
                    Text(
                        text = item.name, style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                        )
                    )
                }, colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LocalColors.current.tabItemSelected,
                    unselectedIconColor = LocalColors.current.tabItemUnSelected,
                    selectedTextColor = LocalColors.current.tabItemSelected,
                    unselectedTextColor = LocalColors.current.tabItemUnSelected,
                    indicatorColor = Color.Transparent
                ), alwaysShowLabel = true, selected = isSelected, onClick = {
                    navController.navigate(item.route) {
                        launchSingleTop = true
                        restoreState = true
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) {
                                saveState = true
                            }
                        }
                    }
                })
            }
        }
        val icon =
            if (PermissionsManager.canViewModule(Module.Dashboard.List)) R.drawable.tab_home else R.drawable.tab_my_account
        val nav =
            if (PermissionsManager.canViewModule(Module.Dashboard.List)) DashboardGraph else if (PermissionsManager.canViewModule(
                    Module.MyAccount.List
                )
            ) MyAccountGraph else null
        if (nav != null) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.TopCenter)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable {
                        navController.navigate(nav) {
                            launchSingleTop = true
                            restoreState = true
                            navController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                        }
                    }, contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = "Home",
                    tint = Color.White,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
