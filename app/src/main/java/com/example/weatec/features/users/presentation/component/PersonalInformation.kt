package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun PersonalInformation(viewModel: PersonalInformationViewModel) {
    ElevatedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.personal_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Row {
                Text(
                    "ID: 4354",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "Creation Date: 22-03-2025",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                )
            }

            FormTextField(
                value = viewModel.fullName.value,
                onValueChange = { viewModel.fullName.value = it },
                placeholder = stringResource(R.string.full_name),
            )
            FormTextField(
                value = viewModel.companyName.value,
                onValueChange = { viewModel.companyName.value = it },
                placeholder = stringResource(R.string.company_name),
            )
            FormTextField(
                value = viewModel.email.value,
                onValueChange = { viewModel.email.value = it },
                placeholder = stringResource(R.string.email),
            )
            FormTextField(
                value = viewModel.address.value,
                onValueChange = { viewModel.address.value = it },
                placeholder = stringResource(R.string.address),
            )

            FormDropdown(
                listOf("asd", "asd"),
                selectedOption = viewModel.state.value,
                onOptionSelected = { viewModel.state.value = it },
                placeholder = stringResource(R.string.state),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = viewModel.city.value,
                    onValueChange = { viewModel.city.value = it },
                    placeholder = stringResource(R.string.city),
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    value = viewModel.zipCode.value,
                    onValueChange = { viewModel.zipCode.value = it },
                    placeholder = stringResource(R.string.zip_code),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = viewModel.primaryPhone.value,
                    onValueChange = { viewModel.primaryPhone.value = it },
                    placeholder = stringResource(R.string.primary_phone),
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    value = viewModel.secondaryPhone.value,
                    onValueChange = { viewModel.secondaryPhone.value = it },
                    placeholder = stringResource(R.string.secondary_phone),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}