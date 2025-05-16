package com.example.weatec.features.usage_record.presentation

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
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsageRecordFilterScreen(
    filters: UsageRecordListFilters,
    onActionClick: (UsageRecordListFilters) -> Unit,
    onCloseClick: () -> Unit
) {

    var pageTitle by remember { mutableStateOf(filters.pageTitle) }
    var scoreFrom by remember { mutableStateOf(filters.scoreFrom) }
    var to by remember { mutableStateOf(filters.to) }
    var appName by remember { mutableStateOf(filters.appName) }
    var url by remember { mutableStateOf(filters.url) }
    var selectedUserName = remember { mutableStateOf(filters.userName) }
    var selectedDeviceName = remember { mutableStateOf(filters.deviceName) }
    var selectedSource = remember { mutableStateOf(filters.source) }
    var selectedType = remember { mutableStateOf(filters.type) }
    var startDate by remember { mutableStateOf(filters.startDate) }
    var endDate by remember { mutableStateOf(filters.endDate) }

//    var selectedUserType = remember { mutableStateOf(filters.selectedUserType) }
    val userTypes = UserType.entries.map { it.name }


    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
//            onActionClick(UsersListFilters(userName, companyName, selectedUserType.value))
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                value = pageTitle,
                onValueChange = { pageTitle = it },
                label = stringResource(R.string.page_title) + ":",
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = scoreFrom,
                    onValueChange = { scoreFrom = it },
                    label = stringResource(R.string.score_from) + ":",
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = to,
                    onValueChange = { to = it },
                    label = stringResource(R.string.to) + ":",
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = appName,
                    onValueChange = { appName = it },
                    label = stringResource(R.string.app_name_field_title) + ":",
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = url,
                    onValueChange = { url = it },
                    label = stringResource(R.string.url) + ":",
                )
            }



            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedUserName.value,
                    onOptionSelected = { selectedUserName.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.user_name_field_title) + ":",
                )
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedDeviceName.value,
                    onOptionSelected = { selectedDeviceName.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.device_name) + ":",
                )
            }


            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedSource.value,
                    onOptionSelected = { selectedSource.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.source) + ":",
                )
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = selectedType.value,
                    onOptionSelected = { selectedType.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.type) + ":",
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
                )

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = stringResource(R.string.end_date) + ":",
                )

            }

        }
    }

}

@Preview(showBackground = true)
@Composable
private fun UsageRecordFilterScreenPreview() {
    WeatecTheme {
        UsageRecordFilterScreen(UsageRecordListFilters(), {}, {})
    }
}