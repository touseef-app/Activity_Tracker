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

    navigation<AuthNav>(startDestination = LoginScreenContent) {
        composable<LoginScreenContent> {
            LoginScreen(
                navigateToDashboard = {
                    navController.navigate(TabsNav) {
                        popUpTo(Splash)
                    }
                },
                navigateToForgotPasswordScreen = {
                    navController.navigate(ForgotPasswordScreenContent)
                }
            )
        }
        composable<ForgotPasswordScreenContent> {
            ForgotPassword(
                navigateToOtpScreen = { navController.navigate(OtpVerificationScreenContent) },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<OtpVerificationScreenContent> {
            OtpScreen(
                navigateToPasswordResetScreen = { navController.navigate(ResetPasswordScreenContent) },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<ResetPasswordScreenContent> {
            ResetPassword(
                navigateToLoginScreen = {
                    navController.navigate(TabsNav) {
                        popUpTo(Splash)
                    }
                },
                onBackPress = { navController.popBackStack() }
            )
        }
    }

}

