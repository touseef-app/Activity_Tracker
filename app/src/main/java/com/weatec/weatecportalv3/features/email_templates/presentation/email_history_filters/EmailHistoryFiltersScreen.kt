package com.weatec.weatecportalv3.features.email_templates.presentation.email_history_filters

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
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryFilters
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFilterViewModel


@Composable
fun EmailHistoryFiltersScreen(
    filters: EmailHistoryFilters,
    onActionClick: (EmailHistoryFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    var batch by remember { mutableStateOf(filters.batch) }
    var subject by remember { mutableStateOf(filters.subject) }
    var recipient by remember { mutableStateOf(filters.recipient) }
    var status by remember { mutableStateOf(filters.status) }
    var startDate by remember { mutableStateOf(filters.startDate) }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                EmailHistoryFilters(
                    batch,
                    subject,
                    recipient,
                    status,
                    startDate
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
                    value = batch ?: "",
                    onValueChange = { batch = it },
                    label = stringResource(R.string.batch) + ":",
                    keyboardType = KeyboardType.Number,
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = subject ?: "",
                    onValueChange = { subject = it },
                    label = stringResource(R.string.subject) + ":",
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = recipient ?: "",
                    onValueChange = { recipient = it },
                    label = stringResource(R.string.recipient) + ":",
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = status ?: "",
                    onValueChange = { subject = it },
                    label = stringResource(R.string.status) + ":",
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
                    inputFormat = EmailHistoryFilters.Companion.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )
            }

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