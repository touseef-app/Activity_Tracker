package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun OtherInformation(viewModel: OtherInformationViewModel) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.other_info), style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormDropdown(
                    listOf(DropdownItem(label = "asd", value = "asdd")),
                    selectedOption = viewModel.congregation.value,
                    onOptionSelected = { viewModel.congregation.value = it },
                    label = stringResource(R.string.congregation),
                    modifier = Modifier.weight(1f)
                )
                FormDropdown(
                    listOf(DropdownItem(label = "asd", value = "asdd")),
                    selectedOption = viewModel.wmrcGroup.value,
                    onOptionSelected = { viewModel.wmrcGroup.value = it },
                    label = stringResource(R.string.wmrc_group),
                    modifier = Modifier.weight(1f)
                )
            }

            FormDropdown(
                listOf(DropdownItem(label = "asd", value = "asdd")),
                selectedOption = viewModel.tempDivisionAccess.value,
                onOptionSelected = { viewModel.tempDivisionAccess.value = it },
                label = stringResource(R.string.temp_division_access),
            )

            FormTextField(
                value = viewModel.billableDevicesCount.value,
                onValueChange = { viewModel.billableDevicesCount.value = it },
                label = stringResource(R.string.billable_device),
            )

            AppCheckbox(
                viewModel.autoDeviceBilling.value,
                onCheckedChange = { viewModel.autoDeviceBilling.value = it },
                "Auto Device Billing"
            )

            FormTextField(
                value = viewModel.note.value,
                onValueChange = { viewModel.note.value = it },
                label = stringResource(R.string.note),
            )

        }
    }
}