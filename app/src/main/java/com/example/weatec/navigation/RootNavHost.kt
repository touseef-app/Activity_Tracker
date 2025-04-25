package com.example.weatec.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.weatec.features.auth.navigation.authNavGraph
import com.example.weatec.features.dashboard.presentation.openIncidents.OpenIncidentsScreen
import com.example.weatec.navigation.tabs.BottomTabsNavigation
import kotlinx.coroutines.delay


@Composable
fun RootNavHost(
    navController: NavHostController, modifier: Modifier = Modifier
) {

    NavHost(
        navController = navController, startDestination = Splash.route, modifier = modifier
    ) {
        composable(Splash.route) {
            SplashScreen(
                onLoginSuccess = { navController.navigate(TabsNav.route) },
                onLogin = { navController.navigate(AuthNav.route) })
        }

        authNavGraph(navController)

        composable(TabsNav.route) {
            BottomTabsNavigation(navController)
        }

        composable(LocalIncidents.route) {
            OpenIncidentsScreen()
        }

    }

}


@Composable
fun SplashScreen(onLoginSuccess: () -> Unit, onLogin: () -> Unit) {

    LaunchedEffect(Unit) {
        delay(500) // optional splash effect
        val isLoggedIn = true
        if (isLoggedIn) {
            onLoginSuccess()
        } else {
            onLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text("Loading...")
    }
}