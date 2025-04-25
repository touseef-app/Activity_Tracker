package com.example.weatec.features.auth.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.navigation.AuthNav
import com.example.weatec.navigation.Splash
import com.example.weatec.navigation.TabsNav


fun NavGraphBuilder.authNavGraph(
    navController: NavHostController
) {
    navigation(
        startDestination = Login.route, route = AuthNav.route
    ) {
        composable(Login.route) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(TabsNav.route) {
                    popUpTo(
                        Splash.route
                    )
                }
            }, onRegister = { navController.navigate(Register.route) })
        }

        composable(Register.route) {
            RegisterScreen(
                onBack = { navController.popBackStack() })
        }
    }
}


@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onRegister: () -> Unit) {
    Column {

        Button({
            onRegister()
        }) {
            Text("Register")
        }

        Button({
            onLoginSuccess()
        }) {
            Text("Home after login")
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit) {
    Column {

        Button({
            onBack()
        }) {
            Text("Back")
        }
    }
}