package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.TextFieldWithValidation
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun PersonalInformation(
    viewModel: PersonalInformationViewModel,
    onSubmit: () -> Unit
) {
    val statesListState by viewModel.statesListState.collectAsState()
    val showStatesListLoading = remember { mutableStateOf(false) }
    val isSubmitted = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {

        snapshotFlow { statesListState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showStatesListLoading.value = true
                    }
                    is DataState.Success -> {
                        showStatesListLoading.value = false
                    }
                    is DataState.Error -> {
                        showStatesListLoading.value = false
                    }
                }
            }
    }

    CustomElevatedCard {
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
                    color = MaterialTheme.colorScheme.tertiary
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

            TextFieldWithValidation(
                value = viewModel.userInfo.fullName,
                onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(fullName = it) },
                label = stringResource(R.string.full_name),
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value
            )

//            FormTextField(
//                value = viewModel.userInfo.fullName,
//                onValueChange = /*viewModel::onNSmr*/ { viewModel.userInfo = viewModel.userInfo.copy(fullName = it) },
//                label = stringResource(R.string.full_name),
//                errorMessage = if(viewModel.userInfo.fullName.isEmpty()) "Please enter Full Name" else null
//            )
            TextFieldWithValidation(
                value = viewModel.userInfo.companyName,
                onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(companyName = it) },
                label = stringResource(R.string.company_name),
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value
            )
            TextFieldWithValidation(
                value = viewModel.userInfo.email,
                onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(email = it) },
                label = stringResource(R.string.email),
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value
            )
            TextFieldWithValidation(
                value = viewModel.userInfo.address,
                onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(address = it) },
                label = stringResource(R.string.address),
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value
            )

            FormDropdown<StateData>(
                statesListState.statesList,
                selectedOption = viewModel.userInfo.state,
                onOptionSelected = { viewModel.userInfo = viewModel.userInfo.copy(state = it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.state),
                isLoading = showStatesListLoading.value
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextFieldWithValidation(
                    value = viewModel.userInfo.city,
                    onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(city = it) },
                    label = stringResource(R.string.city),
                    modifier = Modifier.weight(1f),
                    validationRule = { viewModel.requiredFieldValidation(it)},
                    isFormSubmit = isSubmitted.value

                )
                TextFieldWithValidation(
                    value = viewModel.userInfo.zipCode,
                    onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(zipCode = it) },
                    validationRule = { viewModel.requiredFieldValidation(it)},
                    isFormSubmit = isSubmitted.value,
                    label = stringResource(R.string.zip_code),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextFieldWithValidation(
                    value = viewModel.userInfo.primaryPhone,
                    onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(primaryPhone = it) },
                    validationRule = { viewModel.requiredFieldValidation(it)},
                    isFormSubmit = isSubmitted.value,
                    label = stringResource(R.string.primary_phone),
                    modifier = Modifier.weight(1f)
                )
                TextFieldWithValidation(
                    value = viewModel.userInfo.secondaryPhone,
                    onValueChange = { viewModel.userInfo = viewModel.userInfo.copy(secondaryPhone = it) },
                    validationRule = { viewModel.requiredFieldValidation(it)},
                    isFormSubmit = isSubmitted.value,
                    label = stringResource(R.string.secondary_phone),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}