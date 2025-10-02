package com.example.weatec.features.email_templates.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.features.email_templates.data.EmailHistory
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.presentation.edit_Email_template.EditEmailTemplateScreen
import com.example.weatec.features.email_templates.presentation.email_history.EmailHistoryListScreen
import com.example.weatec.features.email_templates.presentation.email_templates_list.EmailTemplatesListScreen
import com.example.weatec.features.email_templates.presentation.email_templates_list.EmailTemplatesListViewModel
import com.example.weatec.features.incidents.navigation.IncidentsFilter
import com.example.weatec.features.users.navigation.EditContact
import com.example.weatec.navigation.TabsNav
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

fun NavGraphBuilder.emailTemplatesNavGraph(
    navController: NavHostController
) {
    navigation<EmailTemplatesGraph>(startDestination = EmailTemplates) {
        composable<EmailTemplates> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(EmailTemplatesGraph)
            }
            val viewModel: EmailTemplatesListViewModel = hiltViewModel(parentEntry)

            EmailTemplatesListScreen(
                viewModel,
                onAddClick = {
                    navController.navigate(EditEmailTemplate(null))
                },
                onEditClick = {
                    val json = Json.encodeToString(EmailTemplate.serializer(), it)
                    navController.navigate(EditEmailTemplate(json))
                },
                onEmailHistoryClick = {
                    navController.navigate(EmailHistoryList)
                }
            )
        }

        composable<EditEmailTemplate> { backStackEntry ->
            val params: EditEmailTemplate = backStackEntry.toRoute()
            val template = params.templateJson?.let { Json.decodeFromString(EmailTemplate.serializer(), it)}
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(EmailTemplatesGraph)
            }
            val viewModel: EmailTemplatesListViewModel = hiltViewModel(parentEntry)
            EditEmailTemplateScreen(
                template = template,
                onBackClick = {
                    navController.popBackStack()
                },
                onEdit = {
                    viewModel.resetList()
                    navController.popBackStack()
                }
            )
        }

        composable<EmailHistoryList> { backStackEntry ->
            EmailHistoryListScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }

}