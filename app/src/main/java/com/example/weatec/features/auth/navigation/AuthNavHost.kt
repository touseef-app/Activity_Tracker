package com.example.weatec.features.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.auth.presentation.forgotpassword.ForgotPassword
import com.example.weatec.features.auth.presentation.LoginScreen
import com.example.weatec.features.auth.presentation.reset_password.ResetPassword
import com.example.weatec.features.auth.presentation.otp.OtpScreen
import com.example.weatec.navigation.AuthNav


fun NavGraphBuilder.authNavGraph(
    navController: NavHostController
) {

    navigation<AuthNav>(startDestination = LoginScreen) {
        composable<LoginScreen> {
            LoginScreen(
                navigateToForgotPasswordScreen = {
                    navController.navigate(ForgotPassword)
                }
            )
        }
        composable<ForgotPassword> {
            ForgotPassword(
                navigateToOtpScreen = { requestData -> navController.navigate(OtpVerification(request = requestData)) },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<OtpVerification> { backStackEntry ->
            val params: OtpVerification = backStackEntry.toRoute()
            OtpScreen(
                sendOtpRequest = params.request,
                navigateToPasswordResetScreen = { token -> navController.navigate(ResetPassword(token)) },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<ResetPassword> { backStackEntry ->
            val params: ResetPassword = backStackEntry.toRoute()

            ResetPassword(
                token = params.token,
                onBackPress = { navController.popBackStack() }
            )
        }
    }

}

