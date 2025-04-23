package com.example.weatec

import android.R.attr.contentDescription
import android.R.attr.onClick
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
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
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun TabNavigator() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) },
        content = { padding ->
            Box(modifier = Modifier.padding(padding)) {
                Navigation(navController = navController)
            }
        },
    )
}

@Composable
fun Navigation(navController: NavHostController) {

    NavHost(navController,
        startDestination = NavigationItem.Home.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        ) {
        composable(NavigationItem.Home.route) {
            DashboardScreen()
        }
        composable(NavigationItem.LocalIncidents.route) {
            Text(NavigationItem.LocalIncidents.title)
        }
        composable(NavigationItem.Usage.route) {
            Text(NavigationItem.Usage.title)
        }
        composable(NavigationItem.Devices.route) {
            Text(NavigationItem.Devices.title)
        }
        composable(NavigationItem.Users.route) {
            Text(NavigationItem.Users.title)
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        NavigationItem.Usage,
        NavigationItem.LocalIncidents,
        NavigationItem.Home,
        NavigationItem.Devices,
        NavigationItem.Users
    )
    Box {
        NavigationBar(
            containerColor = Color.White,
            contentColor = Color.White,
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
                    },
                    label = {
                        Text(
                            text = item.title,
                            style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = LocalColors.current.tabItem,
                        unselectedIconColor = LocalColors.current.tabItemSelected,
                        selectedTextColor = LocalColors.current.tabItem,
                        unselectedTextColor = LocalColors.current.tabItemSelected,
                        indicatorColor = Color.Transparent
                    ),
                    alwaysShowLabel = true,
                    selected = currentRoute == item.route,
                    onClick = {
                        navController.navigate(item.route) {
                            navController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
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
                    navController.navigate(NavigationItem.Home.route) {
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) {
                                saveState = true
                            }
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            contentAlignment = Alignment.Center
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


sealed class NavigationItem(val route: String, val title: String, val icon: Int) {
    object Home : NavigationItem("home", "Home", R.drawable.tab_dummy)
    object LocalIncidents : NavigationItem("localIncidents", "Incidents", R.drawable.tab_incident)
    object Usage : NavigationItem("usage", "Usage", R.drawable.tab_usage)
    object Devices : NavigationItem("devices", "Devices", R.drawable.tab_devices)
    object Users : NavigationItem("users", "Users", R.drawable.tab_users)
}