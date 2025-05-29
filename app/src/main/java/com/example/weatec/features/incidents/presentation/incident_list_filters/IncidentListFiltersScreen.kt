package com.example.weatec.features.incidents.presentation.incident_list_filters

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
import com.example.weatec.features.incidents.data.IncidentListFilters
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.ui.theme.WeatecTheme


@Composable
fun IncidentListFiltersScreen(
    filters: IncidentListFilters,
    onActionClick: (IncidentListFilters) -> Unit,
    onCloseClick: () -> Unit
) {

    var incidentId by remember { mutableStateOf(filters.incidentId) }
    var incidentName by remember { mutableStateOf(filters.incidentName) }
    var userName by remember { mutableStateOf(filters.userName) }
    var description by remember { mutableStateOf(filters.description) }
    var status by remember { mutableStateOf(filters.status) }
    var startDate by remember { mutableStateOf(filters.startDate) }
    var endDate by remember { mutableStateOf(filters.endDate) }

    val userTypes = UserType.entries.map { it.name }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(IncidentListFilters(incidentId, incidentName, userName,status,description,startDate,endDate))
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
                    value = incidentId,
                    onValueChange = { incidentId = it },
                    label = stringResource(R.string.incident_id) + ":",
                )
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = userTypes,
                    selectedOption = status,
                    onOptionSelected = { status = it },
                    getLabel = { it },
                    label = stringResource(R.string.status) + ":",
                    validator = null,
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

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = incidentName,
                    onValueChange = { incidentName = it },
                    label = stringResource(R.string.incident_name) + ":",
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = userName,
                    onValueChange = { userName = it },
                    label = stringResource(R.string.user_name) + ":",
                )
            }

            FormTextField(
                modifier = Modifier,
                value = description,
                onValueChange = { description = it },
                label = stringResource(R.string.description) + ":",
            )
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun UsageRecordFilterScreenPreview() {
    WeatecTheme {
        IncidentListFiltersScreen(IncidentListFilters(), {}, {})
    }
}