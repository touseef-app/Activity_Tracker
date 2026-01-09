package com.weatec.weatecportalv3.features.email_templates.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryFilters
import com.weatec.weatecportalv3.features.email_templates.data.EmailTemplate
import com.weatec.weatecportalv3.features.email_templates.presentation.edit_Email_template.EditEmailTemplateScreen
import com.weatec.weatecportalv3.features.email_templates.presentation.email_history.EmailHistoryListScreen
import com.weatec.weatecportalv3.features.email_templates.presentation.email_history.EmailHistoryListViewModel
import com.weatec.weatecportalv3.features.email_templates.presentation.email_history_filters.EmailHistoryFiltersScreen
import com.weatec.weatecportalv3.features.email_templates.presentation.email_templates_list.EmailTemplatesListScreen
import com.weatec.weatecportalv3.features.email_templates.presentation.email_templates_list.EmailTemplatesListViewModel
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentsFilter
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFilterViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFiltersScreen
import com.weatec.weatecportalv3.features.incidents.presentation.incidents_list.IncidentsListViewModel
import com.weatec.weatecportalv3.navigation.TabsNav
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
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(EmailTemplatesGraph)
            }
            val viewModel: EmailHistoryListViewModel = hiltViewModel(parentEntry)
            EmailHistoryListScreen(
                viewModel,
                onFilterClick = {
                    navController.navigate(EmailHistoryFilter)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        dialog<EmailHistoryFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(EmailTemplatesGraph)
            }
            val viewModel: EmailHistoryListViewModel = hiltViewModel(parentEntry)

            EmailHistoryFiltersScreen(
                filters = viewModel.selectedFilters.value ?: EmailHistoryFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
                onResetFiltersClick = {
                    viewModel.presetFilters()
                    navController.popBackStack()
                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

    }

}