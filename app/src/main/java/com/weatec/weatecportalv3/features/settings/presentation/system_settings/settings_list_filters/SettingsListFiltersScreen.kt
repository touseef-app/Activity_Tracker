package com.weatec.weatecportalv3.features.settings.presentation.system_settings.settings_list_filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.AppTextField
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.settings.data.SettingsListFilter
import com.weatec.weatecportalv3.features.settings.presentation.system_settings.CommonDataViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors

@Composable
fun SettingsListFiltersScreen(
    viewModel: CommonDataViewModel = hiltViewModel(),
    filters: SettingsListFilter,
    onActionClick: (SettingsListFilter) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.dataState.collectAsState()

    var module = remember { mutableStateOf<String?>(filters.module) }
    var type = remember { mutableStateOf<String?>(filters.type) }
    var description = remember { mutableStateOf<String?>(filters.description) }
    var name = remember { mutableStateOf<String?>(filters.name) }
    var value = remember { mutableStateOf<String?>(filters.value) }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                SettingsListFilter(
                    module.value,
                    type.value,
                    description.value,
                    name = name.value,
                    value = value.value
                )
            )
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormDropdown<String>(
                options = filtersState.modulesList,
                selectedOption = module.value,
                onOptionSelected = { module.value = it },
                getLabel = { state -> state },
                label = stringResource(R.string.module),
                placeholder = "Select...",
                showClearButton = module.value != null,
                onClearDropDown = { module.value = null },
                validator = null,
            )

            FormDropdown<String>(
                options = filtersState.typesList,
                selectedOption = type.value,
                onOptionSelected = { type.value = it },
                getLabel = { state -> state },
                label = stringResource(R.string.type),
                placeholder = "Select...",
                showClearButton = type.value != null,
                onClearDropDown = { type.value = null },
                validator = null,
            )

            FormTextField(
                value = name.value ?: "",
                onValueChange = { name.value = it.ifEmpty { null }},
                label = stringResource(R.string.name)
            )

            FormTextField(
                value = value.value ?: "",
                onValueChange = { value.value = it.ifEmpty { null }},
                label = stringResource(R.string.value)
            )

            AppTextField(
                description.value ?: "",
                { description.value = if (it.isEmpty()) null else it },
                height = 80.dp,
                multiLine = true,
                borderColor = LocalColors.current.textFieldHint,
                textStyle = TextStyle(
                    fontSize = 12.sp, color = LocalColors.current.textFieldHint
                ),
                label = stringResource(R.string.description)
            )

        }
    }

}