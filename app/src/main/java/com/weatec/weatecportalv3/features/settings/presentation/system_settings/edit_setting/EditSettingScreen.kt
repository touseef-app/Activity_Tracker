package com.weatec.weatecportalv3.features.settings.presentation.system_settings.edit_setting

import android.icu.util.TimeZone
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.DateTimePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.features.settings.presentation.system_settings.CommonDataViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditSettingScreen(
    viewModel: EditSettingViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel = hiltViewModel(),
    settingTitle: String,
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current

    val dataState by commonDataViewModel.dataState.collectAsState()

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
                    onBackClick()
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
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(settingTitle, onLeftClick = {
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
                            FormDropdown<String>(
                                modifier = Modifier.weight(1f),
                                options = dataState.modulesList,
                                selectedOption = viewModel.module.value,
                                onOptionSelected = { viewModel.module.value = it },
                                getLabel = { it },
                                label = stringResource(R.string.module) + "*",
                                isLoading = dataState.modulesState == DataState.Loading,
                                placeholder = "Select...",
                                validator = null,
                                showClearButton = viewModel.module.value != null,
                                onClearDropDown = {
                                    viewModel.module.value = null
                                }
                            )

                            FormDropdown<String>(
                                modifier = Modifier.weight(1f),
                                options = dataState.typesList,
                                selectedOption = viewModel.type.value,
                                onOptionSelected = {
                                    viewModel.type.value = it
                                    if (it == "number" || it == "date" || it == "datetime" || it == "boolean") {
                                        viewModel.value.value = ""
                                    }
                                },
                                getLabel = { it },
                                label = stringResource(R.string.type) + "*",
                                isLoading = dataState.typesState == DataState.Loading,
                                placeholder = "Select...",
                                validator = null,
                                showClearButton = viewModel.type.value != null,
                                onClearDropDown = {
                                    viewModel.type.value = null
                                }
                            )
                        }

                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                        ) {
                            FormTextField(
                                modifier = Modifier.weight(1f),
                                value = viewModel.name.value,
                                onValueChange = {
                                    viewModel.name.value = it
                                },
                                label = stringResource(R.string.name) + " *",
                                validator = NotEmptyValidator(stringResource(R.string.name)),
                                isFormSubmit = viewModel.validateForm.value,
                                isEnabled = false
                            )
                            when (viewModel.type.value) {
                                "boolean" -> {
                                    FormDropdown<String>(
                                        modifier = Modifier.weight(1f),
                                        options = listOf("Y", "N"),
                                        selectedOption = viewModel.value.value,
                                        onOptionSelected = { viewModel.value.value = it },
                                        getLabel = { it },
                                        label = stringResource(R.string.value) + ":",
                                        placeholder = "Select...",
                                        validator = null,
                                    )
                                }

                                "number" -> {
                                    FormTextField(
                                        modifier = Modifier.weight(1f),
                                        value = viewModel.value.value,
                                        onValueChange = {
                                            val filtered = it.filterIndexed { index, c ->
                                                c.isDigit() ||
                                                        (c == '.' && !it.take(index)
                                                            .contains('.')) ||
                                                        (index == 0 && c == '-')
                                            }
                                            viewModel.value.value = filtered
                                        },
                                        label = stringResource(R.string.value) + " *",
                                        validator = NotEmptyValidator(stringResource(R.string.value)),
                                        isFormSubmit = viewModel.validateForm.value,
                                        keyboardType = KeyboardType.Number
                                    )
                                }

                                "datetime" -> {
                                    DateTimePickerTextField(
                                        modifier = Modifier.weight(1f),
                                        value = viewModel.value.value,
                                        onValueChange = { viewModel.value.value = it },
                                        label = stringResource(R.string.value) + "*",
                                        inputFormat = "dd-MM-yyyy HH:mm",
                                        displayFormat = "dd/MM/yyyy HH:mm",
                                        timeZone = TimeZone.getTimeZone("UTC")
                                    )
                                }

                                "date" -> {
                                    DatePickerTextField(
                                        modifier = Modifier.weight(1f),
                                        value = viewModel.value.value,
                                        onValueChange = { viewModel.value.value = it },
                                        label = stringResource(R.string.value) + "*",
                                        inputFormat = "dd-MM-yyyy",
                                        displayFormat = "dd/MM/yyyy",
                                        timeZone = TimeZone.getTimeZone("UTC")
                                    )
                                }

                                "email" -> {
                                    FormTextField(
                                        modifier = Modifier.weight(1f),
                                        value = viewModel.value.value,
                                        onValueChange = {
                                            viewModel.value.value = it
                                        },
                                        label = stringResource(R.string.value) + " *",
                                        validator = EmailValidator(),
                                        isFormSubmit = viewModel.validateForm.value,
                                        keyboardType = KeyboardType.Email
                                    )
                                }

                                "password" -> {
                                    FormTextField(
                                        modifier = Modifier.weight(1f),
                                        value = viewModel.value.value,
                                        onValueChange = {
                                            viewModel.value.value = it
                                        },
                                        label = stringResource(R.string.value) + " *",
                                        validator = NotEmptyValidator("Password"),
                                        isFormSubmit = viewModel.validateForm.value,
                                        isPassword = true
                                    )
                                }

                                else -> {
                                    FormTextField(
                                        modifier = Modifier.weight(1f),
                                        value = viewModel.value.value,
                                        onValueChange = {
                                            viewModel.value.value = it
                                        },
                                        label = stringResource(R.string.value) + " *",
                                        validator = NotEmptyValidator(stringResource(R.string.value)),
                                        isFormSubmit = viewModel.validateForm.value,
                                    )
                                }
                            }
                        }

                        FormTextField(
                            value = viewModel.description.value,
                            onValueChange = {
                                viewModel.description.value = it
                            },
                            label = "Description*",
                            validator = NotEmptyValidator(stringResource(R.string.description)),
                            isFormSubmit = viewModel.validateForm.value,
                            height = 80.dp,
                            multiLine = true,
                        )

                    }
                }
                if (PermissionsManager.canViewModule(Module.SystemSettings.Update)) {
                    item {
                        AppFilledButton(
                            text = stringResource(id = R.string.save),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            viewModel.onSave()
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