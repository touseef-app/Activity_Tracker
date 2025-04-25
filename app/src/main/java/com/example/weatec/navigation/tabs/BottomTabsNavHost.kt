package com.example.weatec.navigation.tabs

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key.Companion.Home
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.weatec.R
import com.example.weatec.features.dashboard.navigation.dashboardNavGraph
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardScreen
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun BottomTabsNavigation(rootNavController: NavHostController) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) },
        content = { padding ->
            Box(modifier = Modifier.padding(padding)) {
                Navigation(rootNavController, navController)
            }
        },
    )
}

@Composable
private fun Navigation(
    rootNavController: NavHostController,
    navController: NavHostController
) {

    NavHost(
        navController,
        startDestination = Dashboard.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        dashboardNavGraph(rootNavController)

        composable(LocalIncidents.route) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(LocalIncidents.route)
            }
        }
        composable(Usage.route) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(Usage.route)
            }
        }
        composable(Devices.route) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(Devices.route)
            }
        }
        composable(Users.route) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(Users.route)
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        Usage,
        LocalIncidents,
        Dashboard,
        Devices,
        Users
    )
    Box {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .shadow(20.dp)
                .background(MaterialTheme.colorScheme.primary),
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            items.forEach { item ->
                NavigationBarItem(
                    icon = {
                        Icon(
                            painterResource(id = item.icon),
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    }, label = {
                        Text(
                            text = item.title, style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                            )
                        )
                    }, colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = LocalColors.current.tabItem,
                        unselectedIconColor = LocalColors.current.tabItemSelected,
                        selectedTextColor = LocalColors.current.tabItem,
                        unselectedTextColor = LocalColors.current.tabItemSelected,
                        indicatorColor = Color.Transparent
                    ), alwaysShowLabel = true, selected = currentRoute == item.route, onClick = {
                        navController.navigate(item.route) {
                            navController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    })
            }
        }

        Box(
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable {
                    navController.navigate(Dashboard.route) {
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) {
                                saveState = true
                            }
                        }
                        launchSingleTop = true
                        restoreState = true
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
