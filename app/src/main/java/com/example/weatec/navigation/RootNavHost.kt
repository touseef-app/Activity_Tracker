package com.example.weatec.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.weatec.features.auth.navigation.authNavGraph
import com.example.weatec.features.drawer.Drawer
import com.example.weatec.features.splash.presentation.SplashScreen
import com.example.weatec.navigation.tabs.BottomTabsNavigation


@Composable
fun RootNavHost(
    navController: NavHostController,startDestination: Any, modifier: Modifier = Modifier
) {

    NavHost(
        navController = navController, startDestination = startDestination, modifier = modifier
    ) {
        composable<Splash>(enterTransition = { EnterTransition.None }) {
            Box(Modifier.fillMaxSize().background(Color.Red))
            /*SplashScreen(onLoginSuccess = {
                navController.navigate(TabsNav)
            }, onLogin = {
                navController.navigate(AuthNav)
            })*/
        }

        authNavGraph(navController)

        composable<TabsNav> {
            Drawer(navController) {
                BottomTabsNavigation(navController)
            }
//            BottomTabsNavigation(navController)
        }

    }

}


