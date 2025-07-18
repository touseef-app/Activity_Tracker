package com.example.weatec.features.settings.presentation.ref_category_levels.edit_ref_category_level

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.IntValidator
import com.example.weatec.core.utils.NotEmptyValidator
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditRefCategoryLevelScreen(
    viewModel: EditRefCategoryLevelViewModel = hiltViewModel(),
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
                        FormTextField(
                            modifier = Modifier,
                            value = viewModel.categoryLevelCD.value ?: "",
                            onValueChange = {},
                            label = "Category Level Code*",
                            validator = NotEmptyValidator(stringResource(R.string.name)),
                            isFormSubmit = viewModel.validateForm.value,
                            isEnabled = false
                        )

                        FormTextField(
                            modifier = Modifier,
                            value = viewModel.pointNr.value ?: "",
                            onValueChange = {
                                val filtered = it.filterIndexed { index, c ->
                                    c.isDigit()
                                }
                                viewModel.pointNr.value = filtered
                            },
                            label = "Points*",
                            validator = IntValidator(fieldName = "Points"),
                            isFormSubmit = viewModel.validateForm.value,
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
                if (PermissionsManager.canViewModule(Module.RefCategoryLevels.Update)) {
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