package com.example.weatec.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatec.features.auth.navigation.authNavGraph
import com.example.weatec.features.contacts.navigation.contactsNavGraph
import com.example.weatec.features.dashboard.navigation.dashboardNavGraph
import com.example.weatec.features.devices.navigation.devicesNavGraph
import com.example.weatec.features.incidents.navigation.incidentsNavGraph
import com.example.weatec.features.usage_record.navigation.usageRecordNavGraph
import com.example.weatec.features.users.navigation.usersNavGraph
import com.example.weatec.navigation.tabs.BottomTabsNavigation


@Composable
fun RootNavHost(
    navController: NavHostController, startDestination: Any, modifier: Modifier = Modifier
) {
    val tabsNavController = rememberNavController()

    NavHost(
        navController = navController, startDestination = startDestination, modifier = modifier
    ) {
//        composable<Splash>(enterTransition = { EnterTransition.None }) {
//            Box(
//                Modifier
//                    .fillMaxSize()
//                    .background(Color.Red)
//            )
//        }

        authNavGraph(navController)

        composable<TabsNav> {
            BottomTabsNavigation(tabsNavController, navController)
        }

        dashboardNavGraph(navController)

        incidentsNavGraph(navController)

        usageRecordNavGraph(navController)

        devicesNavGraph(navController, tabsNavController)

        usersNavGraph(navController)

        contactsNavGraph(navController)

    }

}


