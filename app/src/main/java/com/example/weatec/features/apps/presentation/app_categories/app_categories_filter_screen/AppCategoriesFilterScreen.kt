package com.example.weatec.features.apps.presentation.app_categories.app_categories_filter_screen


import android.R.attr.label
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.IntValidator
import com.example.weatec.features.apps.data.AppCategoriesFilters
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppGroupFilters
import com.example.weatec.features.apps.presentation.app_categories.CategoriesCommonDataViewModel
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppGroupsFilterScreen
import com.example.weatec.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun AppCategoriesFilterScreen(
    viewModel: AppCategoriesFilterViewModel = hiltViewModel(),
    commonDataViewModel: CategoriesCommonDataViewModel,
    filters: AppCategoriesFilters,
    onActionClick: (AppCategoriesFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by commonDataViewModel.filtersState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.populateFilters(filters)
    }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            viewModel.onSave()?.let { onActionClick(it) }
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                viewModel.categoryID.value ?: "",
                onValueChange = {
                    val filtered = it.filterIndexed { index, c ->
                        c.isDigit()
                    }
                    viewModel.categoryID.value = filtered
                },
                label = "ID:",
                keyboardType = KeyboardType.Number,
                validator = IntValidator(fieldName = "ID")
            )
            FormTextField(
                viewModel.categoryName.value ?: "",
                { viewModel.categoryName.value = it.ifEmpty { null } },
                label = stringResource(R.string.name) + ":",
            )

            FormDropdown<String>(
                options = filtersState.typesList,
                selectedOption = viewModel.categoryType.value,
                onOptionSelected = { viewModel.categoryType.value = it },
                getLabel = { state -> state },
                label = stringResource(R.string.type) + ":",
                placeholder = "Select...",
                showClearButton = viewModel.categoryType.value != null,
                onClearDropDown = { viewModel.categoryType.value = null },
                validator = null,
            )

            FormDropdown<AppCategoryLevel>(
                options = filtersState.levelsList,
                selectedOption = viewModel.categoryLevel.value,
                onOptionSelected = { viewModel.categoryLevel.value = it },
                getLabel = { state -> "${state.categoryLevelCD} : (${state.pointNr} points)" },
                label = stringResource(R.string.level) + ":",
                placeholder = "Select...",
                showClearButton = viewModel.categoryLevel.value != null,
                onClearDropDown = { viewModel.categoryLevel.value = null },
                validator = null,
            )

        }
    }

}


@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        AppGroupsFilterScreen(
            filters = AppGroupFilters(),
            onActionClick = {},
            onResetFiltersClick = {},
            onCloseClick = {})
    }
}