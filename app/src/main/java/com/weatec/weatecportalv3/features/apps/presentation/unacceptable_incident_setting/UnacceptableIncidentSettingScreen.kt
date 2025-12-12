package com.weatec.weatecportalv3.features.apps.presentation.unacceptable_incident_setting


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
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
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
import com.weatec.weatecportalv3.core.utils.ScoreValidator
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.settings.data.RefLevel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UnacceptableIncidentSettingScreen(
    viewModel: UnacceptableIncidentSettingViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current

    val dataState by viewModel.dataState.collectAsState()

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

        NavBar(stringResource(id = R.string.Unacceptable_incident_setting), onLeftClick = {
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
                            value = viewModel.name.value,
                            onValueChange = {
                                viewModel.name.value = it
                            },
                            label = stringResource(R.string.incident_name) + " *",
                            validator = NotEmptyValidator(stringResource(R.string.incident_name)),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormTextField(
                            value = viewModel.description.value,
                            onValueChange = {
                                viewModel.description.value = it
                            },
                            label = "Description AppNamePlaceHolder is a constant and will be replaced by respective App name.",
                            validator = NotEmptyValidator(stringResource(R.string.description)),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormTextField(
                            value = viewModel.score.value,
                            onValueChange = {
                                val filtered = it.filterIndexed { index, c ->
                                    c.isDigit()
                                }
                                viewModel.score.value = filtered
                            },
                            label = "Score* Score range of selected Level is from 750 to 999",
                            keyboardType = KeyboardType.Number,
                            validator = ScoreValidator(min = 750.0, max = 999.0),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                        ) {
                            FormDropdown<IncidentStatus>(
                                modifier = Modifier.weight(1f),
                                options = dataState.statusesList,
                                selectedOption = viewModel.status.value,
                                onOptionSelected = { viewModel.status.value = it },
                                getLabel = { it.description ?: "" },
                                label = stringResource(R.string.status) + ":",
                                isLoading = dataState.statusesState == DataState.Loading,
                                placeholder = "Select...",
                                validator = null,
                                showClearButton = viewModel.status.value != null,
                                onClearDropDown = {
                                    viewModel.status.value = null
                                }
                            )

                            FormDropdown<RefLevel>(
                                modifier = Modifier.weight(1f),
                                options = dataState.levelsList,
                                selectedOption = viewModel.level.value,
                                onOptionSelected = { viewModel.level.value = it },
                                getLabel = { it.levelDisplayCd ?: "" },
                                label = stringResource(R.string.level) + ":",
                                isLoading = dataState.levelsState == DataState.Loading,
                                placeholder = "Select...",
                                validator = null,
                                showClearButton = viewModel.level.value != null,
                                onClearDropDown = {
                                    viewModel.level.value = null
                                }
                            )
                        }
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