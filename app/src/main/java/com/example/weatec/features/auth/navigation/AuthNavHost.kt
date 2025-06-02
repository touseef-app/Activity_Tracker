package com.example.weatec.features.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.features.auth.presentation.forgotpassword.ForgotPassword
import com.example.weatec.features.auth.presentation.LoginScreen
import com.example.weatec.features.auth.presentation.reset_password.ResetPassword
import com.example.weatec.features.auth.presentation.otp.OtpScreen
import com.example.weatec.navigation.AuthNav
import kotlinx.serialization.json.Json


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
                navigateToOtpScreen = { requestData ->
                    val requestJson = Json.encodeToString(ForgotPasswordInfo.serializer(), requestData)
                    navController.navigate(OtpVerification(requestJson = requestJson))
                                      },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<OtpVerification> { backStackEntry ->
            val params: OtpVerification = backStackEntry.toRoute()
            val requestData = Json.decodeFromString(ForgotPasswordInfo.serializer(), params.requestJson)
            OtpScreen(
                sendOtpRequest = requestData,
//                navigateToPasswordResetScreen = { token -> navController.navigate(ResetPassword(token)) },
                navigateToLoginScreen = {
                    navController.navigate(LoginScreen) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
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

