package com.weatec.weatecportalv3.features.categories.presentation.category_list_filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.categories.data.CategoriesListFilters


@Composable
fun CategoryListFiltersScreen(
    viewModel: CategoryListFilterViewModel = hiltViewModel(),
    filters: CategoriesListFilters,
    onActionClick: (CategoriesListFilters) -> Unit,
//    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.filtersState.collectAsState()

    var sourceId by remember { mutableStateOf(filters.sourceId) }
    var name by remember { mutableStateOf(filters.name) }
    var type by remember { mutableStateOf(filters.type) }
    var level by remember { mutableStateOf(filters.level) }
    var reportingModification by remember { mutableStateOf(filters.topLevelName != null) }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                CategoriesListFilters(
                    sourceId = if (sourceId == "") null else sourceId,
                    name = if (name == "") null else name,
                    type = type,
                    level = level,
                    if (reportingModification) "Reporting Modification" else null
                )
            )
        },
//        secondaryButtonTitle = "Reporting Modification", onSecondaryClick = {
//            onActionClick(
//                CategoriesListFilters(
//                    sourceId = if (sourceId == "") null else sourceId,
//                    name = if (name == "") null else name,
//                    type = type,
//                    level = level,
//                    "Reporting Modification")
//            )
//        },
        onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = sourceId ?: "",
                    onValueChange = { sourceId = it },
                    label = stringResource(R.string.source_id) + ":",
//                    keyboardType = KeyboardType.Number,
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = name ?: "",
                    onValueChange = { name = it },
                    label = stringResource(R.string.name) + ":",
//                    keyboardType = KeyboardType.Number,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.typesList,
                    selectedOption = type,
                    onOptionSelected = { type = it },
                    getLabel = { it.categoryTypeCd ?: "" },
                    label = stringResource(R.string.type) + ":",
                    isLoading = filtersState.typesState == DataState.Loading,
                    showClearButton = type != null,
                    onClearDropDown = {
                        type = null
                    },
                    placeholder = "Select...",
                    validator = null,
                )

                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.levelsList,
                    selectedOption = level,
                    onOptionSelected = { level = it },
                    getLabel = { "${it.categoryLevelCD} (${it.pointNr})" },
                    label = stringResource(R.string.level) + ":",
                    isLoading = filtersState.levelsState == DataState.Loading,
                    showClearButton = level != null,
                    onClearDropDown = {
                        level = null
                    },
                    placeholder = "Select...",
                    validator = null,
                )
            }
            AppCheckbox(
                checked = reportingModification,
                onCheckedChange = { reportingModification = it },
                label = "Reporting Modification",
            )
        }
    }

}

//@Preview(showBackground = true)
//@Composable
//private fun UsageRecordFilterScreenPreview() {
//    WeatecTheme {
//        IncidentListFiltersScreen(IncidentListFilters(), {}, {})
//    }
//}