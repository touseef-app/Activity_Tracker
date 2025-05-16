package com.example.weatec.features.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.auth.presentation.ForgotPassword
import com.example.weatec.features.auth.presentation.LoginScreen
import com.example.weatec.features.auth.presentation.ResetPassword
import com.example.weatec.features.auth.presentation.otp.OtpScreen
import com.example.weatec.navigation.AuthNav
import com.example.weatec.navigation.Splash
import com.example.weatec.navigation.TabsNav


fun NavGraphBuilder.authNavGraph(
    navController: NavHostController
) {

    navigation<AuthNav>(startDestination = LoginScreen) {
        composable<LoginScreen> {
            LoginScreen(
                navigateToDashboard = {
                    navController.navigate(TabsNav) {
                        popUpTo(Splash)
                    }
                },
                navigateToForgotPasswordScreen = {
                    navController.navigate(ForgotPassword)
                }
            )
        }
        composable<ForgotPassword> {
            ForgotPassword(
                navigateToOtpScreen = { navController.navigate(OtpVerification) },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<OtpVerification> {
            OtpScreen(
                navigateToPasswordResetScreen = { navController.navigate(ResetPassword) },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<ResetPassword> {
            ResetPassword(
                onBackPress = { navController.popBackStack() }
            )
        }
    }

}

