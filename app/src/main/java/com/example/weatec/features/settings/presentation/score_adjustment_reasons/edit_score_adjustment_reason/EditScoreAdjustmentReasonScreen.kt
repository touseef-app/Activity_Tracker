package com.example.weatec.features.settings.presentation.score_adjustment_reasons.edit_score_adjustment_reason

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
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.IntValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.features.contacts.data.Contact
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditScoreAdjustmentReasonScreen(
    viewModel: EditScoreAdjustmentReasonViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onReasonUpdate: () -> Unit,
    onReasonDelete: () -> Unit,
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
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onReasonUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onReasonDelete()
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

        NavBar(stringResource(R.string.edit_score_adjustment_reason), onLeftClick = {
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
                if (PermissionsManager.canViewModule(Module.ScoreAdjustmentReasons.Delete)) {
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
//                    Image(
//                        painterResource(R.drawable.ic_trash),
//                        contentDescription = null,
//                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                        modifier = Modifier
//                            .clickable(onClick = {
//                                viewModel.showDeleteDialog.value = true
//                            }),
//                    )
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
                            value = viewModel.reasonName.value ?: "",
                            onValueChange = { viewModel.reasonName.value = it },
                            label = "Name*",
                            validator = NotEmptyValidator(stringResource(R.string.name)),
                            isFormSubmit = viewModel.validateForm.value,
                        )
                    }
                }
                if (PermissionsManager.canViewModule(Module.ScoreAdjustmentReasons.Update)) {
                    item {
                        AppFilledButton(
                            text = stringResource(id = R.string.save),
                            modifier = Modifier.fillMaxWidth()
                        ) {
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