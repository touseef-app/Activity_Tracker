package com.weatec.weatecportalv3.features.categories.presentation.add_category


import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.presentation.category_list_filters.CategoryListFilterViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AddCategoryScreen(
    viewModel: AddCategoryViewModel = hiltViewModel(),
    filterViewModel: CategoryListFilterViewModel = hiltViewModel(),
    isUpdating: Boolean = false,
    category: Category? = null,
    onBackClick: ()-> Unit,
    onActionPerformed: ()-> Unit,
) {

    val context = LocalContext.current
    val filtersState by filterViewModel.filtersState.collectAsState()

    LaunchedEffect(Unit) {
        if (isUpdating && category != null){
            viewModel.populate(category,types = filtersState.typesList, levels = filtersState.levelsList)
        }
    }

    LaunchedEffect(filtersState) {

        if ( isUpdating && category != null && viewModel.type.value == null && filtersState.typesList.isNotEmpty()){
            viewModel.populateType(category, filtersState.typesList)
        }
        if ( isUpdating && category != null && viewModel.level.value == null && filtersState.levelsList.isNotEmpty()){
            viewModel.populateLevel(category, filtersState.levelsList)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onActionPerformed()
                }

                else -> {}

            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(id = if (isUpdating) R.string.edit_category else R.string.add_category),
                leftIcon = painterResource(R.drawable.ic_back),
                onLeftClick = { onBackClick() }
            )
        },
        content = { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                    item {
                        Text(
                            stringResource(R.string.zvelo_categories_are_based_on_id_text),
                            style = MaterialTheme.typography.bodyMedium)
                    }

                    item {
                        FormTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = viewModel.sourceId.value ?: "",
                            onValueChange = { viewModel.sourceId.value = it },
                            label = stringResource(R.string.source_id),
                        )
                    }

                    item {
                        FormTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = viewModel.topLevelName.value ?: "",
                            onValueChange = { viewModel.topLevelName.value = it },
                            label = stringResource(R.string.top_level_name),
                        )
                    }

                    item {
                        FormTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = viewModel.name.value ?: "",
                            onValueChange = { viewModel.name.value = it },
                            label = stringResource(R.string.name) + "*",
                            validator = NotEmptyValidator(stringResource(R.string.name)),
                            isFormSubmit = viewModel.validateForm.value,
                        )
                    }

                    item {
                        FormDropdown(
                            modifier = Modifier.fillMaxWidth(),
                            options = filtersState.typesList,
                            selectedOption = viewModel.type.value,
                            onOptionSelected = { viewModel.type.value = it },
                            getLabel = { it.categoryTypeCd ?: "" },
                            label = stringResource(R.string.type) + "*",
                            isLoading = filtersState.typesState == DataState.Loading,
                            showClearButton = viewModel.type.value != null,
                            onClearDropDown = {
                                viewModel.type.value = null
                            },
                            validator = DropDownValidator(stringResource(R.string.type)),
                            isFormSubmit = viewModel.validateForm.value,
                            placeholder = "Select...",
                        )
                    }

                    item {
                        FormDropdown(
                            modifier = Modifier.fillMaxWidth(),
                            options = filtersState.levelsList,
                            selectedOption = viewModel.level.value,
                            onOptionSelected = { viewModel.level.value = it },
                            getLabel = { "${it.categoryLevelCD} (${it.pointNr})" },
                            label = stringResource(R.string.level) + "*",
                            isLoading = filtersState.levelsState == DataState.Loading,
                            showClearButton = viewModel.level.value != null,
                            onClearDropDown = {
                                viewModel.level.value = null
                            },
                            validator = DropDownValidator(stringResource(R.string.level)),
                            isFormSubmit = viewModel.validateForm.value,
                            placeholder = "Select...",
                        )
                    }

                    item {
                        FormTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = viewModel.description.value ?: "",
                            onValueChange = { viewModel.description.value = it },
                            label = stringResource(R.string.description),
                            multiLine = true,
                        )
                    }

                    item {
                        AppFilledButton(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(R.string.save),
                            enabled = if (!isUpdating) true else PermissionsManager.canViewModule(
                                Module.Categories.Update
                            )
                        ) {
                            if (!isUpdating) {
                                viewModel.addCategory()
                            } else if (category != null) {
                                viewModel.updateCategory(category)
                            }
                        }
                    }
                }
            if (viewModel.showLoader.value) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {}
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }
    )

}

//@Preview(showBackground = true)
//@Composable
//private fun UsageRecordFilterScreenPreview() {
//    WeatecTheme {
//        IncidentListFiltersScreen(IncidentListFilters(), {}, {})
//    }
//}

