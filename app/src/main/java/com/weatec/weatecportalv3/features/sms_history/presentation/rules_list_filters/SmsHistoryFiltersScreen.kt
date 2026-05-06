package com.weatec.weatecportalv3.features.sms_history.presentation.rules_list_filters

import android.icu.util.TimeZone
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.sms_history.data.SmsHistoryFilters
import com.weatec.weatecportalv3.features.system_rules.presentation.CommonDataViewModel

@Composable
fun SmsHistoryFiltersScreen(
    commonDataViewModel: CommonDataViewModel = hiltViewModel(),
    filters: SmsHistoryFilters,
    onActionClick: (SmsHistoryFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val message = remember { mutableStateOf<String?>(filters.message) }
    val recipient = remember { mutableStateOf<String?>(filters.recipient) }
    val status = remember { mutableStateOf<String?>(filters.status) }
    val date = remember { mutableStateOf(filters.date) }

    LaunchedEffect(Unit) {
        commonDataViewModel.getRuleTypes()
        commonDataViewModel.getGroups()
        commonDataViewModel.getUsers()
        commonDataViewModel.getDevices()
    }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                SmsHistoryFilters(
                    message = message.value,
                    recipient = recipient.value,
                    status = status.value,
                    date = date.value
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
                message.value ?: "",
                { message.value = it.ifEmpty { null } },
                label = stringResource(R.string.message) + ":",
                modifier = Modifier.fillMaxWidth(),
            )
            FormTextField(
                recipient.value ?: "",
                { recipient.value = it.ifEmpty { null } },
                label = stringResource(R.string.recipient) + ":",
                modifier = Modifier.fillMaxWidth(),
            )
            FormTextField(
                status.value ?: "",
                { status.value = it.ifEmpty { null } },
                label = stringResource(R.string.status) + ":",
                modifier = Modifier.fillMaxWidth(),
            )
            DatePickerTextField(
                modifier = Modifier,
                value = date.value ?: "",
                onValueChange = { date.value = it },
                label = stringResource(R.string.date) + ":",
                inputFormat = IncidentListFilters.Companion.DATE_FORMAT,
                displayFormat = "yyyy-MM-dd",
                timeZone = TimeZone.getTimeZone("UTC")
            )

        }
    }

}