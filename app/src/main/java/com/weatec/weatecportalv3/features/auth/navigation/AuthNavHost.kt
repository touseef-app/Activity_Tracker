package com.weatec.weatecportalv3.features.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.features.auth.domain.ForgotPasswordInfo
import com.weatec.weatecportalv3.features.auth.presentation.forgotpassword.ForgotPassword
import com.weatec.weatecportalv3.features.auth.presentation.LoginScreen
import com.weatec.weatecportalv3.features.auth.presentation.reset_password.ResetPasswordScreen
import com.weatec.weatecportalv3.features.auth.presentation.otp.OtpScreen
import com.weatec.weatecportalv3.navigation.AuthNav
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
                    val requestJson =
                        Json.encodeToString(ForgotPasswordInfo.serializer(), requestData)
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
                navigateToResetPasswordScreen = { token -> navController.navigate(ResetPassword(token)) },
//                navigateToLoginScreen = {
//                    navController.navigate(LoginScreen) {
//                        popUpTo(navController.graph.startDestinationId) {
//                            inclusive = true
//                        }
//                        launchSingleTop = true
//                    }
//                },
                onBackPress = { navController.popBackStack() }
            )
        }
        composable<ResetPassword> { backStackEntry ->
            val params: ResetPassword = backStackEntry.toRoute()

            ResetPasswordScreen(
                token = params.token,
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
    }

}

