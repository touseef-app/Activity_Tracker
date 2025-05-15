package com.example.weatec.features.devices.presentation.devices_filter_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.LocalActivity
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun DevicesFilterScreen(
    filters: DeviceListFilters,
    deviceSources: List<DropdownItem>,
    devicePlatforms: List<DropdownItem>,
    deviceAssignments: List<DropdownItem>,
    onActionClick: (DeviceListFilters) -> Unit,
    onCloseClick: () -> Unit
) {

    val list = listOf(DropdownItem(label = "asd", value = "asdd"))

    var name by remember { mutableStateOf(filters.deviceName) }
    var source = remember { mutableStateOf(filters.deviceSource) }
    var platform = remember { mutableStateOf(filters.devicePlatform) }
    var assignment = remember { mutableStateOf(filters.deviceAssignment) }

    CustomDialog(
        primaryButtonTitle = "Search", onPrimaryClick = {
            onActionClick(DeviceListFilters(name, source.value, platform.value, assignment.value))
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                name,
                { name = it },
                label = stringResource(R.string.device_name) + ":",
            )
            FormDropdown(
                options = deviceSources,
                selectedOption = source.value,
                onOptionSelected = { source.value = it },
                label = stringResource(R.string.device_source) + ":",
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = devicePlatforms,
                    selectedOption = platform.value,
                    onOptionSelected = { platform.value = it },
                    label = stringResource(R.string.device_platform) + ":",
                )

                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = deviceAssignments,
                    selectedOption = assignment.value,
                    onOptionSelected = { assignment.value = it },
                    label = stringResource(R.string.device_assignment) + ":",
                )
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        DevicesFilterScreen(filters = DeviceListFilters(), deviceSources = emptyList(), devicePlatforms = emptyList(), deviceAssignments = emptyList(), onActionClick = {}, onCloseClick = {})
    }
}