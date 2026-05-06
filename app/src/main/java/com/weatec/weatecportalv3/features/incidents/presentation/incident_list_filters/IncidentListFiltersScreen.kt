package com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters

import android.icu.util.TimeZone
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus


@Composable
fun IncidentListFiltersScreen(
    closingMultipleIncidents: Boolean = false,
    showingMyIncidents: Boolean = false,
    viewModel: IncidentListFilterViewModel = hiltViewModel(),
    filters: IncidentListFilters,
    onActionClick: (IncidentListFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.filtersState.collectAsState()

    var incidentId by remember { mutableStateOf(filters.incidentId) }
    var incidentName by remember { mutableStateOf(filters.incidentName) }
    var user by remember { mutableStateOf(filters.user) }
    var description by remember { mutableStateOf(filters.description) }
    var status by remember { mutableStateOf(filters.status) }
    var startDate by remember { mutableStateOf(filters.startDate) }
    var endDate by remember { mutableStateOf(filters.endDate) }

    var scoreFrom by remember { mutableStateOf(filters.scoreFrom) }
    var scoreTo by remember { mutableStateOf(filters.scoreTo) }
    var appName by remember { mutableStateOf(filters.appName) }
    var congregation by remember { mutableStateOf(filters.congregation) }
    var deviceName by remember { mutableStateOf(filters.device) }
    var usageType by remember { mutableStateOf(filters.usageType) }
    var deviceType by remember { mutableStateOf(filters.deviceType) }
    var source by remember { mutableStateOf(filters.source) }

    LaunchedEffect(Unit) {
        if (!showingMyIncidents) {
            viewModel.loadData()
        }
    }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                IncidentListFilters(
                    incidentId,
                    incidentName,
                    user,
                    status,
                    description,
                    startDate,
                    endDate, scoreFrom,
                    scoreTo,
                    appName,
                    congregation,
                    deviceName,
                    usageType,
                    deviceType,
                    source
                )
            )
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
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
                    value = incidentName ?: "",
                    onValueChange = { incidentName = it },
                    label = stringResource(R.string.incident_name) + ":",
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = incidentId ?: "",
                    onValueChange = { it ->
                        incidentId = it.filter { it.isDigit() }.ifEmpty { null }
                    },
                    label = stringResource(R.string.incident_id) + ":",
                    keyboardType = KeyboardType.Number,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                if (!showingMyIncidents) {
                    FormDropdown<User>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.usersList,
                        selectedOption = user,
                        onOptionSelected = { user = it },
                        getLabel = { it.name ?: "" },
                        label = stringResource(R.string.user_name) + ":",
                        isLoading = filtersState.usersState == DataState.Loading,
                        showClearButton = user != null,
                        onClearDropDown = {
                            user = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )
                }

                FormDropdown<IncidentStatus>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.statusesList,
                    selectedOption = status,
                    onOptionSelected = { status = it },
                    getLabel = {
                        if (closingMultipleIncidents) it.refStatusCd ?: "" else it.description ?: ""
                    },
                    label = stringResource(R.string.status) + ":",
                    isLoading = filtersState.statusesState == DataState.Loading,
                    placeholder = "Select...",
                    validator = null,
                )
            }
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = scoreFrom ?: "",
                    onValueChange = { scoreFrom = it },
                    label = stringResource(R.string.score_from) + ":",
                    keyboardType = KeyboardType.Number,
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = scoreTo ?: "",
                    onValueChange = { scoreTo = it },
                    label = stringResource(R.string.to) + ":",
                    keyboardType = KeyboardType.Number,
                )
            }
            if (closingMultipleIncidents) {
                /*
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {

                    FormDropdown<Device>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.devicesList,
                        selectedOption = deviceName,
                        onOptionSelected = { deviceName = it },
                        getLabel = { it.name ?: "" },
                        label = stringResource(R.string.device_name) + ":",
                        isLoading = filtersState.devicesState == DataState.Loading,
                        showClearButton = deviceName != null,
                        onClearDropDown = {
                            deviceName = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )

                    FormDropdown<DeviceType>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.deviceTypesList,
                        selectedOption = deviceType,
                        onOptionSelected = { deviceType = it },
                        getLabel = { it.name ?: "" },
                        label = stringResource(R.string.device_type) + ":",
                        isLoading = filtersState.deviceTypesState == DataState.Loading,
                        showClearButton = deviceType != null,
                        onClearDropDown = {
                            deviceType = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )
                }
                */

                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {

                    FormDropdown<CongregationGroup>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.congregationGroupsList,
                        selectedOption = congregation,
                        onOptionSelected = { congregation = it },
                        getLabel = { it.name ?: "" },
                        label = stringResource(R.string.congregation) + ":",
                        isLoading = filtersState.congregationGroupsState == DataState.Loading,
                        showClearButton = congregation != null,
                        onClearDropDown = {
                            congregation = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )

                    FormDropdown<DropdownItem>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.usageTypeList,
                        selectedOption = usageType,
                        onOptionSelected = { usageType = it },
                        getLabel = { it.label ?: "" },
                        label = stringResource(R.string.usage_type) + ":",
//                        isLoading = filtersState.devicesState == DataState.Loading,
                        showClearButton = usageType != null,
                        onClearDropDown = {
                            usageType = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )
                }

                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {

                    FormDropdown<String>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.sourcesList,
                        selectedOption = source,
                        onOptionSelected = { source = it },
                        getLabel = { it },
                        label = stringResource(R.string.source) + ":",
//                        isLoading = filtersState.deviceTypesState == DataState.Loading,
                        showClearButton = source != null,
                        onClearDropDown = {
                            source = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )

                    FormTextField(
                        modifier = Modifier.weight(1f),
                        value = appName ?: "",
                        onValueChange = { appName = it },
                        label = stringResource(R.string.app_name_field_title) + ":",
                    )
                }

                /*
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {

                    FormTextField(
                        modifier = Modifier.weight(1f),
                        value = scoreFrom ?: "",
                        onValueChange = { scoreFrom = it },
                        label = stringResource(R.string.score_from) + ":",
                        keyboardType = KeyboardType.Number,
                    )
                    FormTextField(
                        modifier = Modifier.weight(1f),
                        value = scoreTo ?: "",
                        onValueChange = { scoreTo = it },
                        label = stringResource(R.string.to) + ":",
                        keyboardType = KeyboardType.Number,
                    )
                }
                */
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = startDate ?: "",
                    onValueChange = { startDate = it },
                    label = stringResource(R.string.start_date) + ":",
                    inputFormat = IncidentListFilters.Companion.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = endDate ?: "",
                    onValueChange = { endDate = it },
                    label = stringResource(R.string.end_date) + ":",
                    inputFormat = IncidentListFilters.Companion.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

            }



            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                FormDropdown<Device>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.devicesList,
                    selectedOption = deviceName,
                    onOptionSelected = { deviceName = it },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.device_name) + ":",
                    isLoading = filtersState.devicesState == DataState.Loading,
                    showClearButton = deviceName != null,
                    onClearDropDown = {
                        deviceName = null
                    },
                    placeholder = "Select...",
                    validator = null,
                )

                if(closingMultipleIncidents){
                    FormDropdown<DeviceType>(
                        modifier = Modifier.weight(1f),
                        options = filtersState.deviceTypesList,
                        selectedOption = deviceType,
                        onOptionSelected = { deviceType = it },
                        getLabel = { it.name ?: "" },
                        label = stringResource(R.string.device_type) + ":",
                        isLoading = filtersState.deviceTypesState == DataState.Loading,
                        showClearButton = deviceType != null,
                        onClearDropDown = {
                            deviceType = null
                        },
                        placeholder = "Select...",
                        validator = null,
                    )
                }
            }

            FormTextField(
                modifier = Modifier,
                value = description ?: "",
                onValueChange = { description = it },
                label = stringResource(R.string.description) + ":",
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