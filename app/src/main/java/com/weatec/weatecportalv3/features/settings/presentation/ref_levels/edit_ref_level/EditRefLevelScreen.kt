package com.weatec.weatecportalv3.features.settings.presentation.ref_levels.edit_ref_level


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditRefLevelScreen(
    viewModel: EditRefLevelViewModel = hiltViewModel(),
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

        NavBar(stringResource(R.string.edit_ref_level), onLeftClick = {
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
                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                        ) {
                            FormTextField(
                                modifier = Modifier.weight(1f),
                                value = viewModel.levelDisplayCd.value ?: "",
                                onValueChange = {
//                                viewModel.levelDisplayCd.value = it
                                },
                                label = "Ref Level*",
                                validator = NotEmptyValidator(stringResource(R.string.name)),
                                isFormSubmit = viewModel.validateForm.value,
                                isEnabled = false
                            )

                            FormTextField(
                                modifier = Modifier.weight(1f),
                                value = viewModel.startValue.value ?: "",
                                onValueChange = {
                                    viewModel.startValue.value = it
                                },
                                label = "Start Value Nr*",
                                validator = NotEmptyValidator("Start Value Nr"),
                                isFormSubmit = viewModel.validateForm.value,
                            )
                        }
                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                        ) {
                            FormTextField(
                                modifier = Modifier.weight(1f),
                                value = viewModel.endValue.value ?: "",
                                onValueChange = {
                                    viewModel.endValue.value = it
                                },
                                label = "End Value Nr*",
                                validator = NotEmptyValidator("End Value Nr"),
                                isFormSubmit = viewModel.validateForm.value,
                            )

                            FormDropdown<String>(
                                modifier = Modifier.weight(1f),
                                options = listOf("Y", "N"),
                                selectedOption = viewModel.createIncidentYN.value,
                                onOptionSelected = { viewModel.createIncidentYN.value = it },
                                getLabel = { it },
                                label = "Create Incident*",
                                placeholder = "Select...",
                                validator = null,
                            )
                        }

                        FormDropdown<String>(
                            modifier = Modifier,
                            options = listOf("RED", "GREEN", "GRAY", "ORANGE"),
                            selectedOption = viewModel.flagURL.value,
                            onOptionSelected = { viewModel.flagURL.value = it },
                            getLabel = { it },
                            label = "Flag URL*",
                            placeholder = "Select...",
                            validator = null,
                        )
                    }
                }
                if (PermissionsManager.canViewModule(Module.RefLevels.Update)) {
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
}