package com.weatec.weatecportalv3.features.settings.presentation.header_quick_links.edit_header_link


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.UrlValidator
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditHeaderLinkScreen(
    viewModel: EditHeaderLinkViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onUpdate: () -> Unit
) {

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onUpdate()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}

            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(if (viewModel.id != null) R.string.edit_header_link else R.string.create_header_link),
            onLeftClick = {
                onBackClick()
            },
            rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    if (viewModel.id != null && PermissionsManager.canViewModule(Module.HeaderQuickLinks.Delete)) {
                        IconButton(
                            onClick = {
                                viewModel.showDeleteDialog.value = true
                            },
                            modifier = Modifier.size(24.dp),
                            content = {
                                Image(
                                    painterResource(R.drawable.ic_trash),
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(20.dp),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                                )
                            }
                        )
                    }
                }
            })

        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(WindowInsets.ime.asPaddingValues()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        FormTextField(
                            modifier = Modifier,
                            value = viewModel.name.value ?: "",
                            onValueChange = {
                                viewModel.name.value = it
                            },
                            label = "Title*",
                            validator = NotEmptyValidator("Title"),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormTextField(
                            modifier = Modifier,
                            value = viewModel.url.value ?: "",
                            onValueChange = {
                                viewModel.url.value = it
                            },
                            label = "URL*",
                            validator = UrlValidator(),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormDropdown<String>(
                            modifier = Modifier,
                            options = listOf("Y", "N"),
                            selectedOption = viewModel.enableYN.value,
                            onOptionSelected = { viewModel.enableYN.value = it },
                            getLabel = { it },
                            label = "Enable YN*",
                            placeholder = "Select...",
                            validator = DropDownValidator("URL"),
                            isFormSubmit = viewModel.validateForm.value,
                        )
                    }
                }
                // if user wants to add viewModel.id will be null so button will be visible,
                // if user wants to update we will check update permission
                if (viewModel.id == null || PermissionsManager.canViewModule(Module.HeaderQuickLinks.Update)) {
                    item {
                        AppFilledButton(
                            text = stringResource(id = R.string.save),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            viewModel.validateForm.value = true
                            viewModel.onSave()
                            focusManager.clearFocus()
                        }
                    }
                }
            }
        }
    }
    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

    if (viewModel.showDeleteDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                viewModel.showDeleteDialog.value = false
                viewModel.onDelete()
            },
            onCancel = {
                viewModel.showDeleteDialog.value = false
            })
    }
}