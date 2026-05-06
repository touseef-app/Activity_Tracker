package com.weatec.weatecportalv3.features.apps.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppRadioButton
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormDropdownWithSections
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.data.DeviceState
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun DeviceCategorizationInfo(
    modifier: Modifier,
    title: String,
    deviceState: DeviceState?,
    onDeviceStateChange: (DeviceState?) -> Unit,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    refCategoryLevelsList: List<RefCategoryLevel>,
    appTypesList: List<AppType>,
    forceDisable: Boolean,
    enabled: Boolean = false,
    checked: Boolean? = null,
    checkboxLabel: String = "",
    onCheckedChange: ((Boolean) -> Unit)? = null
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(25.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title, style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(end = 4.dp)
            )
            if (checked != null && forceDisable) {
                AppCheckbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    label = checkboxLabel,
                    labelStyle = TextStyle(
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    size = 15.dp,
                )
            }
        }

        FormDropdownWithSections<AppGuidelineCategory>(
            options = groupedAppGuidelineCategories,
            selectedOption = deviceState?.selectedGuideline,
            onOptionSelected = {
                onDeviceStateChange(deviceState?.copy(selectedGuideline = it))
            },
            getLabel = { state -> state.name ?: "" },
            placeholder = "Select...",
            validator = null,
            isEnabled = enabled
        )

        val selected = deviceState?.selectedAppType

        val private = appTypesList.firstOrNull { it.appTypeId == 1 }
        if (private != null) {
            AppRadioButton(
                checked = private.appTypeId == selected?.appTypeId,
                onCheckedChange = {
                    onDeviceStateChange(deviceState?.copy(selectedAppType = private))
                },
                label = private.name ?: "Private",
                isEnabled = enabled
            )
        }

        val privateUnless = appTypesList.firstOrNull { it.appTypeId == 4 }
        if (privateUnless != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                AppRadioButton(
                    checked = privateUnless.appTypeId == selected?.appTypeId,
                    onCheckedChange = {
                        onDeviceStateChange(deviceState?.copy(selectedAppType = privateUnless))
                    },
                    label = privateUnless.name ?: "Private Unless",
                    isEnabled = enabled
                )

                FormTextField(
                    value = deviceState?.manualScore ?: "",
                    onValueChange = {
                        val filtered = it.filterIndexed { index, c ->
                            c.isDigit() ||
                                    (c == '.' && !it.take(index).contains('.')) ||
                                    (index == 0 && c == '-')
                        }
                        onDeviceStateChange(deviceState?.copy(manualScore = filtered))
                    },
                    keyboardType = KeyboardType.Number,
                    isEnabled = enabled
                )
            }
        }
        val monitored = appTypesList.firstOrNull { it.appTypeId == 3 }
        if (monitored != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                AppRadioButton(
                    checked = monitored.appTypeId == selected?.appTypeId,
                    onCheckedChange = {
                        onDeviceStateChange(deviceState?.copy(selectedAppType = monitored))
                    },
                    label = monitored.name ?: "Monitored",
                    isEnabled = enabled
                )

                FormDropdown<RefCategoryLevel>(
                    options = refCategoryLevelsList,
                    selectedOption = deviceState?.selectedCategoryLevel,
                    onOptionSelected = {
                        onDeviceStateChange(deviceState?.copy(selectedCategoryLevel = it))
                    },
                    getLabel = { state -> state.categoryLevelCD ?: "" },
                    placeholder = "Select...",
                    validator = null,
                    isEnabled = enabled
                )
            }
        }
        val unacceptable = appTypesList.firstOrNull { it.appTypeId == 2 }
        if (unacceptable != null) {
            AppRadioButton(
                checked = unacceptable.appTypeId == selected?.appTypeId,
                onCheckedChange = {
                    onDeviceStateChange(deviceState?.copy(selectedAppType = unacceptable))
                },
                label = unacceptable.name ?: "Unacceptable",
                isEnabled = enabled
            )
        }
    }
}