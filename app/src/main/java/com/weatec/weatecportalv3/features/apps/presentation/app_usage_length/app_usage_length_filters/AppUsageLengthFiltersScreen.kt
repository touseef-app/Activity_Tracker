package com.weatec.weatecportalv3.features.apps.presentation.app_usage_length.app_usage_length_filters

import android.icu.util.TimeZone
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.utils.IntValidator
import com.weatec.weatecportalv3.features.apps.data.AppUsageLengthFilters
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters

@Composable
fun AppUsageLengthFiltersScreen(
    filters: AppUsageLengthFilters,
    onActionClick: (AppUsageLengthFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val id = remember { mutableStateOf(filters.id) }
    val name = remember { mutableStateOf(filters.name) }
    val packageName = remember { mutableStateOf(filters.packageName) }
    val timeSpent = remember { mutableStateOf(filters.timeSpent) }
    val eventDate = remember { mutableStateOf(filters.eventDate) }


    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                filters.copy(
                    id = id.value,
                    name = name.value,
                    packageName = packageName.value,
                    timeSpent = timeSpent.value,
                    eventDate = eventDate.value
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

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    id.value ?: "",
                    onValueChange = {
                        val filtered = it.filterIndexed { index, c ->
                            c.isDigit()
                        }
                        id.value = filtered.ifEmpty { null }
                    },
                    label = "ID:",
                    keyboardType = KeyboardType.Number,
                    validator = IntValidator(fieldName = "ID"),
                    modifier = Modifier.weight(1f)
                )

                FormTextField(
                    name.value ?: "",
                    { name.value = it.ifEmpty { null } },
                    label = stringResource(R.string.name) + ":",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    packageName.value ?: "",
                    { packageName.value = it.ifEmpty { null } },
                    label = stringResource(R.string.app_package_name) + ":",
                    modifier = Modifier.weight(1f)
                )

                FormTextField(
                    timeSpent.value ?: "",
                    onValueChange = {
                        val filtered = it.filterIndexed { index, c ->
                            c.isDigit()
                        }
                        timeSpent.value = filtered.ifEmpty { null }
                    },
                    label = stringResource(R.string.times_spent) + ":",
                    keyboardType = KeyboardType.Number,
                    validator = IntValidator(fieldName = "TimeSpent"),
                    modifier = Modifier.weight(1f)
                )
            }

            DatePickerTextField(
                modifier = Modifier,
                value = eventDate.value ?: "",
                onValueChange = { eventDate.value = it },
                label = stringResource(R.string.event_date) + ":",
                inputFormat = UsageRecordListFilters.Companion.DATE_FORMAT,
                displayFormat = "MM/dd/yyyy",
                timeZone = TimeZone.getTimeZone("UTC")
            )
        }
    }

}