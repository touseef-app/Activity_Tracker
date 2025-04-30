package com.example.weatec.features.auth.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatec.features.auth.presentation.ForgotPassword
import com.example.weatec.features.auth.presentation.LoginScreen
import com.example.weatec.features.auth.presentation.ResetPassword
import com.example.weatec.features.auth.presentation.otp.OtpScreen

const val AUTH_ROUTE = "auth"

@Composable
fun AuthGraph(
    navController: NavHostController = rememberNavController(),
    onNavigateToHome: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = LoginScreenContent
    ) {
        composable<LoginScreenContent> {
            LoginScreen(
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
                navigateToLoginScreen = {},
                onBackPress = { navController.popBackStack() }
            )
        }

    }
}