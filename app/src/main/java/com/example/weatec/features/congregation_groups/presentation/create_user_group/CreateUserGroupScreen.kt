package com.example.weatec.features.congregation_groups.presentation.create_user_group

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
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.ScoreValidator
import com.example.weatec.features.settings.presentation.score_adjustment_flags.edit_score_adjustment_flag.EditScoreAdjustmentFlagViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CreateUserGroupScreen(
    viewModel: CreateUserGroupViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onCreate: () -> Unit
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
                    onCreate()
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
            stringResource(R.string.create_user_group),
            onLeftClick = {
                onBackClick()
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
                            label = stringResource(R.string.group_name) + "*",
                            validator = NotEmptyValidator("Title"),
                            isFormSubmit = viewModel.validateForm.value,
                        )
                    }
                }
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
    if (viewModel.showLoader.value) {
        ProgressDialog()
    }
}