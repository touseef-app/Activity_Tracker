package com.example.weatec.features.email_templates.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.features.email_templates.presentation.EmailTemplatesListScreen

fun NavGraphBuilder.emailTemplatesNavGraph(
    navController: NavHostController
) {
    navigation<EmailTemplatesGraph>(startDestination = EmailTemplates) {
        composable<EmailTemplates> { backStackEntry ->
            EmailTemplatesListScreen()
        }
    }

}