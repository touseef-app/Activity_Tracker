package com.example.weatec.features.settings.presentation.score_adjustment_flags.edit_score_adjustment_flag

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.DropDownValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.ScoreValidator
import com.example.weatec.core.utils.UrlValidator
import com.example.weatec.features.contacts.data.Contact
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditScoreAdjustmentFlagScreen(
    viewModel: EditScoreAdjustmentFlagViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onUpdate: () -> Unit
) {

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showDeleteDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onUpdate()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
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
            stringResource(if (viewModel.scoreFlag.value?.flagId != null) R.string.edit_score_adjustment_flag else R.string.create_score_adjustment_flag),
            onLeftClick = {
                onBackClick()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    if ( viewModel.id != null && PermissionsManager.canViewModule(Module.QuickScoreAdjustments.Delete)) {
                        IconButton(
                            onClick = {
                                showDeleteDialog.value = true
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
//                        Image(
//                            painterResource(R.drawable.ic_trash),
//                            contentDescription = null,
//                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                            modifier = Modifier
//                                .clickable(onClick = {
//                                    showDeleteDialog.value = true
//                                }),
//                        )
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
                            value = viewModel.score.value ?: "",
                            onValueChange = {
                                viewModel.score.value = it
                            },
                            label = "Score*",
                            validator = ScoreValidator(),
                            isFormSubmit = viewModel.validateForm.value,
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
                if (PermissionsManager.canViewModule(Module.QuickScoreAdjustments.Update)) {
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
    if (showDeleteDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showDeleteDialog.value = false
                viewModel.deleteFlag()
            },
            onCancel = {
                showDeleteDialog.value = false
            })
    }
}