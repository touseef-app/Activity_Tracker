package com.example.weatec.features.incidents.presentation.incident_list_filters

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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.incidents.data.IncidentListFilters
import com.example.weatec.features.incidents.data.IncidentStatus


@Composable
fun IncidentListFiltersScreen(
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
                    endDate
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

                FormDropdown<IncidentStatus>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.statusesList,
                    selectedOption = status,
                    onOptionSelected = { status = it },
                    getLabel = { it.description ?: "" },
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

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = startDate ?: "",
                    onValueChange = { startDate = it },
                    label = stringResource(R.string.start_date) + ":",
                    inputFormat = IncidentListFilters.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = endDate ?: "",
                    onValueChange = { endDate = it },
                    label = stringResource(R.string.end_date) + ":",
                    inputFormat = IncidentListFilters.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

            }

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
                    onValueChange = { incidentId = it.filter { it.isDigit() } },
                    label = stringResource(R.string.incident_id) + ":",
                    keyboardType = KeyboardType.Number,
                )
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