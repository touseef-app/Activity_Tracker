package com.example.weatec.features.email_templates.presentation

import android.R.attr.onClick
import android.content.Context
import android.icu.util.TimeZone
import android.net.Uri
import android.text.Html
import android.widget.TextView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.device_high_scoring.data.DeviceHighScoring
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.ui.theme.LocalColors
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EmailTemplatesListScreen(
    viewModel: EmailTemplatesListViewModel = hiltViewModel(),
    onAddClick: () -> Unit = {},
    onEmailHistoryClick: () -> Unit = {}
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val showDeleteDialog = remember { mutableStateOf(false) }
    val showPreviewDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.emailTemplatesList.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.email_templates
            ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                drawerController.open()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))

                    if (PermissionsManager.canViewModule(Module.EmailTemplates.ViewHistory)) {
                        AppOutlinedFilledButton(
                            modifier = Modifier.height(30.dp), text = "Email History",
                            contentPadding = PaddingValues(vertical = 0.dp, horizontal = 4.dp),
                            textStyle = TextStyle(fontSize = 12.sp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            onEmailHistoryClick()
                        }
                    }
                    if (PermissionsManager.canViewModule(Module.EmailTemplates.Store)) {
                        IconButton(
                            {
                                onAddClick()
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            })

        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
//            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {
                    Spacer(modifier = Modifier.padding(0.dp))
                }
                val emailTemplatesList = viewModel.emailTemplatesList.value
                items(emailTemplatesList) { item ->
                    EmailTemplateCard(
                        item,
                        onClick = {
                            if (PermissionsManager.canViewModule(Module.EmailTemplates.View)) {
                                viewModel.selectedTemplate.value = item
                                showPreviewDialog.value = true
                            } else {
                                Toast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDeleteClick = {
                            viewModel.selectedTemplate.value = item
                            showDeleteDialog.value = true
                        },
                        onEditClick = {
                            viewModel.selectedTemplate.value = item
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.padding(5.dp))
                }
                if (viewModel.showLoader.value && viewModel.emailTemplatesList.value.isNotEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                            contentAlignment = Alignment.Center
                        ) {
                            Loader()
                        }
                    }
                }
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.emailTemplatesList.value.isEmpty()) {
        ProgressDialog()
    }

    if (showDeleteDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showDeleteDialog.value = false
                viewModel.deleteTemplate()
            },
            onCancel = {
                showDeleteDialog.value = false
            })
    }

    if (showPreviewDialog.value) {
        PreviewEmailTemplateDialog(
            html = viewModel.selectedTemplate.value?.body ?: "",
            onBackClick = {
                viewModel.selectedTemplate.value = null
                showPreviewDialog.value = false
            }
        )
    }

}

@Composable
private fun EmailTemplateCard(
    data: EmailTemplate,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    CustomElevatedCard(onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.name),
                    text = data.templateName ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.description),
                    text = data.templateDescription ?: "N/A",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.total_records),
                text = if (data.updatedAt != null) formatDateString(
                    data.updatedAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                ) else "N/A",
            )

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HorizontalDivider(color = LocalColors.current.horizontalDivider, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
//                if (PermissionsManager.canViewModule(Module.EmailTemplates.View)) {
//                    IconButton(onClick = {}) {
//                        Icon(
//                            painterResource(R.drawable.ic_visibility),
//                            contentDescription = null,
//                            modifier = Modifier.size(20.dp)
//                        )
//                    }
//                }

                if (PermissionsManager.canViewModule(Module.EmailTemplates.Update)) {
                    IconButton(onClick = {}) {
                        Icon(
                            painterResource(R.drawable.ic_edit_pencil),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (PermissionsManager.canViewModule(Module.EmailTemplates.Delete)) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            painterResource(R.drawable.ic_trash),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
