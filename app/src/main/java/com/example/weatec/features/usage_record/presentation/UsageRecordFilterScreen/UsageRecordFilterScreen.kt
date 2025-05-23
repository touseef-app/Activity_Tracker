package com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen

import android.icu.util.TimeZone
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsageRecordFilterScreen(
    viewModel: UsageRecordFilterViewModel = hiltViewModel(),
    filters: UsageRecordListFilters,
    onActionClick: (UsageRecordListFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.filtersState.collectAsState()

    var pageTitle by remember { mutableStateOf(filters.pageTitle) }
    var scoreFrom by remember { mutableStateOf(filters.scoreFrom) }
    var to by remember { mutableStateOf(filters.scoreTo) }
    var appName by remember { mutableStateOf(filters.appName) }
    var url by remember { mutableStateOf(filters.url) }
    var selectedUser = remember { mutableStateOf(filters.user) }
    var selectedDevice = remember { mutableStateOf(filters.device) }
    var selectedSource = remember { mutableStateOf(filters.source) }
    var selectedType = remember { mutableStateOf(filters.type) }
    var startDate by remember { mutableStateOf(filters.startDate) }
    var endDate by remember { mutableStateOf(filters.endDate) }



    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                UsageRecordListFilters(
                    pageTitle = pageTitle,
                    scoreFrom = scoreFrom,
                    scoreTo = to,
                    appName = appName,
                    url = url,
                    user = selectedUser.value,
                    device = selectedDevice.value,
                    source = selectedSource.value,
                    type = selectedType.value,
                    startDate = startDate,
                    endDate = endDate
                )
            )
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                value = pageTitle ?: "",
                onValueChange = { pageTitle = if (it.isEmpty()) null else it },
                label = stringResource(R.string.page_title) + ":",
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = scoreFrom ?: "",
                    onValueChange = { scoreFrom = it },
                    label = stringResource(R.string.score_from) + ":",
                    keyboardType = KeyboardType.Number
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = to ?: "",
                    onValueChange = { to = it },
                    label = stringResource(R.string.to) + ":",
                    keyboardType = KeyboardType.Number
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = appName ?: "",
                    onValueChange = { appName = if (it.isEmpty()) null else it },
                    label = stringResource(R.string.app_name_field_title) + ":",
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = url ?: "",
                    onValueChange = { url = if (it.isEmpty()) null else it },
                    label = stringResource(R.string.url) + ":",
                )
            }



            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.usersList,
                    selectedOption = selectedUser.value,
                    onOptionSelected = {
                        selectedUser.value = it
                        selectedDevice.value = null
                        viewModel.getUserDevices(it.userId ?: 0)
                    },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.user_name_field_title) + ":",
                    isLoading = filtersState.usersState == DataState.Loading,
                    showClearButton = selectedUser.value != null,
                    onClearDropDown = {
                        selectedUser.value = null
                        selectedDevice.value = null
                        viewModel.getAllDevices()
                    },
                    placeholder = "Select..."
                )
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.devicesList,
                    selectedOption = selectedDevice.value,
                    onOptionSelected = { selectedDevice.value = it },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.device_name) + ":",
                    isLoading = filtersState.devicesState == DataState.Loading,
                    showClearButton = selectedDevice.value != null,
                    onClearDropDown = { selectedDevice.value = null },
                    placeholder = "Select..."
                )
            }


            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.sourcesList,
                    selectedOption = selectedSource.value,
                    onOptionSelected = { selectedSource.value = it },
                    getLabel = { it.label },
                    label = stringResource(R.string.source) + ":",
                    isLoading = filtersState.sourcesState == DataState.Loading,
                    showClearButton = selectedSource.value != null,
                    onClearDropDown = { selectedSource.value = null },
                    placeholder = "Select..."
                )
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.typesList,
                    selectedOption = selectedType.value,
                    onOptionSelected = { selectedType.value = it },
                    getLabel = { it.label },
                    label = stringResource(R.string.type) + ":",
                    showClearButton = selectedType.value != null,
                    onClearDropDown = { selectedType.value = null },
                    placeholder = "Select..."
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = stringResource(R.string.start_date) + ":",
                    inputFormat = UsageRecordListFilters.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = stringResource(R.string.end_date) + ":",
                    inputFormat = UsageRecordListFilters.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

            }

        }
    }

}

@Preview(showBackground = true)
@Composable
private fun UsageRecordFilterScreenPreview() {
    WeatecTheme {
        UsageRecordFilterScreen(
            filters = UsageRecordListFilters(),
            onActionClick = {},
            onCloseClick = {},
            onResetFiltersClick = {}
        )
    }
}