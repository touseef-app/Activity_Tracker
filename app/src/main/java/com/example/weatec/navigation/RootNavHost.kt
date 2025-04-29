package com.example.weatec.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.weatec.features.auth.navigation.authNavGraph
import com.example.weatec.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.example.weatec.features.splash.SplashScreen
import com.example.weatec.navigation.tabs.BottomTabsNavigation


@Composable
fun RootNavHost(
    navController: NavHostController, modifier: Modifier = Modifier
) {

    NavHost(
        navController = navController,
        startDestination = Splash,
        modifier = modifier
    ) {
        composable<Splash>(enterTransition = { EnterTransition.None }) {
            SplashScreen(
                onLoginSuccess = {
                    navController.navigate(TabsNav)
                },
                onLogin = {
                    navController.navigate(AuthNav)
                })
        }

        authNavGraph(navController)

        composable<TabsNav> {
            BottomTabsNavigation(navController)
        }

        composable<OpenIncidents> {
            OpenIncidentsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

    }

}


