package com.example.weatec.navigation.tabs

import android.R.attr.layoutDirection
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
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
import androidx.navigation.compose.rememberNavController
import com.example.weatec.R
import com.example.weatec.features.dashboard.navigation.DashboardGraph
import com.example.weatec.features.dashboard.navigation.DashboardScreen
import com.example.weatec.features.dashboard.navigation.UsersFilterScreen
import com.example.weatec.features.dashboard.navigation.UsersListScreen
import com.example.weatec.features.dashboard.navigation.dashboardNavGraph
import com.example.weatec.features.dashboard.navigation.dashboardTabNavGraph
import com.example.weatec.features.devices.navigation.DevicesFilterScreen
import com.example.weatec.features.devices.navigation.DevicesListScreen
import com.example.weatec.features.devices.navigation.devicesNavGraph
import com.example.weatec.features.devices.navigation.devicesTabNavGraph
import com.example.weatec.features.incidents.navigation.IncidentsFilterScreen
import com.example.weatec.features.incidents.navigation.IncidentsListScreen
import com.example.weatec.features.incidents.navigation.incidentsNavGraph
import com.example.weatec.features.incidents.navigation.incidentsTabNavGraph
import com.example.weatec.features.usage_record.navigation.UsageRecordFilterScreen
import com.example.weatec.features.usage_record.navigation.UsageRecordListScreen
import com.example.weatec.features.usage_record.navigation.usageRecordNavGraph
import com.example.weatec.features.usage_record.navigation.usageRecordTabNavGraph
import com.example.weatec.features.users.navigation.usersNavGraph
import com.example.weatec.features.users.navigation.usersTabNavGraph
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun BottomTabsNavigation(rootController: NavHostController) {
    val navController = rememberNavController()
//    val currentBackStack by navController.currentBackStackEntryAsState()
//    val currentRoute = currentBackStack?.destination?.route

//    // routes where to show tab bar
//    val items = listOf(
//        DashboardScreen,
//        UsersListScreen,
//        UsersFilterScreen,
//        DevicesListScreen,
//        DevicesFilterScreen,
//        UsageRecordListScreen,
//        UsageRecordFilterScreen,
//        IncidentsListScreen,
//        IncidentsFilterScreen
//    )
//    val routes = items.map { it.toString().substringBefore("@") }
//    val showBottomBar = currentRoute in routes
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
//        topBar = { Spacer(Modifier.height(0.dp)) },
        bottomBar = {
//            AnimatedVisibility(
//                visible = showBottomBar,
//                enter = slideInVertically(
//                    animationSpec = tween(durationMillis = 350),
//                    initialOffsetY = { it }
//                ),
//                exit = slideOutVertically(
//                    animationSpec = tween(durationMillis = 350),
//                    targetOffsetY = { it }
//                )
//            ) {
                BottomNavigationBar(navController)
//            }
        },
        content = { padding ->
            Box(
                modifier = Modifier
                    .padding( start =  padding.calculateLeftPadding(layoutDirection))
                    .padding( end =  padding.calculateRightPadding(layoutDirection))
                    .padding( bottom =  padding.calculateBottomPadding())
//                    .animateContentSize(animationSpec = tween(100))
            ) {
                Navigation(rootController, navController)
            }
        },
    )
}

@Composable
private fun Navigation(rootController: NavHostController, navController: NavHostController) {


    NavHost(
        navController = navController,
        startDestination = DashboardGraph,
    ) {

        dashboardTabNavGraph(rootController)

        incidentsTabNavGraph(rootController, navController)

        usageRecordTabNavGraph(rootController, navController)

        devicesTabNavGraph(rootController, navController)

        usersTabNavGraph(rootController, navController)

    }
}

@Composable
private fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomScreens.Usage,
        BottomScreens.LocalIncidents,
        BottomScreens.Dashboard,
        BottomScreens.Devices,
        BottomScreens.Users
    )
    val insets = WindowInsets.navigationBars.asPaddingValues()
    Box(
        modifier = Modifier
            .height(100.dp.plus(insets.calculateBottomPadding()))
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
                    ), alwaysShowLabel = true,
                    selected = isSelected,
                    onClick = {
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

        Box(
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable {
                    navController.navigate(DashboardGraph) {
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
                painter = painterResource(id = R.drawable.tab_home),
                contentDescription = "Home",
                tint = Color.White,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
