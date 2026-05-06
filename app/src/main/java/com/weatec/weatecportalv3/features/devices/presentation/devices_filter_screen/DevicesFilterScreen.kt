package com.weatec.weatecportalv3.features.devices.presentation.devices_filter_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.features.devices.data.DeviceListFilters
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun DevicesFilterScreen(
    viewModel: DevicesFilterViewModel = hiltViewModel(),
    filters: DeviceListFilters,
    onActionClick: (DeviceListFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.filtersState.collectAsState()

    var name = remember { mutableStateOf(filters.deviceName) }
    var source = remember { mutableStateOf(filters.deviceSource) }
    var platform = remember { mutableStateOf(filters.devicePlatform) }
    var assignment = remember { mutableStateOf(filters.deviceAssignment) }
    val deviceType = remember { mutableStateOf(filters.deviceType) }
    val deviceId = remember { mutableStateOf(filters.deviceId) }
    val subscriptionName = remember { mutableStateOf(filters.subscriptionName) }
    val subscriptionEmail = remember { mutableStateOf(filters.subscriptionEmail) }

    CustomDialog(
        primaryButtonTitle = "Search", onPrimaryClick = {
            onActionClick(
                DeviceListFilters(
                    deviceName = name.value,
                    deviceSource = source.value,
                    devicePlatform = platform.value,
                    deviceAssignment = assignment.value,
                    deviceType = deviceType.value,
                    deviceId = deviceId.value,
                    subscriptionName = subscriptionName.value,
                    subscriptionEmail = subscriptionEmail.value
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
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    deviceId.value ?: "",
                    { deviceId.value = it.ifEmpty { null } },
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.device_id) + ":",
                )
                FormTextField(
                    name.value ?: "",
                    { name.value = it.ifEmpty { null } },
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.device_name) + ":",
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    subscriptionName.value ?: "",
                    { subscriptionName.value = it.ifEmpty { null } },
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.subscription_name) + ":",
                )
                FormTextField(
                    subscriptionEmail.value ?: "",
                    { subscriptionEmail.value = it.ifEmpty { null } },
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.subscription_email) + ":",
                )
            }

            FormDropdown<DropdownItem>(
                options = filtersState.sourcesList,
                selectedOption = source.value,
                onOptionSelected = { source.value = it },
                getLabel = { it.label },
                label = stringResource(R.string.device_source) + ":",
                placeholder = if (source.value == null) "Select..." else "",
                showClearButton = source.value != null,
                onClearDropDown = { source.value = null },
                validator = null,
            )
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
//            ) {
            FormDropdown<DropdownItem>(
                modifier = Modifier,//.weight(1f),
                options = filtersState.platformsList,
                selectedOption = platform.value,
                onOptionSelected = { platform.value = it },
                getLabel = { it.label },
                label = stringResource(R.string.device_platform) + ":",
                placeholder = if (platform.value == null) "Select..." else "",
                showClearButton = platform.value != null,
                onClearDropDown = { platform.value = null },
                validator = null,
            )

            FormDropdown<DropdownItem>(
                modifier = Modifier,//.weight(1f),
                options = filtersState.deviceAssignments,
                selectedOption = assignment.value,
                onOptionSelected = { assignment.value = it },
                getLabel = { it.label },
                label = stringResource(R.string.device_assignment) + ":",
                placeholder = if (assignment.value == null) "Select..." else "",
                showClearButton = assignment.value != null,
                onClearDropDown = { assignment.value = null },
                validator = null,
            )
//            }

            FormDropdown<DeviceType>(
                modifier = Modifier,//.weight(1f),
                options = filtersState.devicesList,
                selectedOption = deviceType.value,
                onOptionSelected = { deviceType.value = it },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.device_type) + ":",
                placeholder = if (deviceType.value == null) "Select..." else "",
                showClearButton = deviceType.value != null,
                onClearDropDown = { deviceType.value = null },
                validator = null,
            )
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        DevicesFilterScreen(
            filters = DeviceListFilters(),
            onActionClick = {},
            onResetFiltersClick = {},
            onCloseClick = {})
    }
}