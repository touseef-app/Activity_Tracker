package com.weatec.weatecportalv3.features.users.presentation.component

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.PhoneNumberVisualTransformation
import com.weatec.weatecportalv3.core.utils.PhoneValidator
import com.weatec.weatecportalv3.core.utils.ZipCodeValidator
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun PersonalInformation(
    viewModel: PersonalInformationViewModel,
    isAddingUser: Boolean,
    onSubmit: () -> Unit
) {
    val statesListState by viewModel.statesListState.collectAsState()
    val showStatesListLoading = remember { mutableStateOf(false) }
//    val isSubmitted = remember { mutableStateOf(false) }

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
                    else -> {}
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
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            if (!isAddingUser) {
                Row {
                    Text(
                        "ID: ${viewModel.userInfo.userId}",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "Creation Date: ${
                            formatDateString(
                                input = viewModel.userInfo.createdDate ?: "",
                                outputFormat = "dd-MM-yyyy"
                            )
                        }",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            FormTextField(
                value = viewModel.userInfo.fullName,
                onValueChange = {
                    viewModel.userInfo = viewModel.userInfo.copy(fullName = it)
                },
                label = stringResource(R.string.full_name) + " *",
                validator = NotEmptyValidator(stringResource(R.string.full_name)),
                isFormSubmit = viewModel.validateForm.value,
                focusKey = stringResource(R.string.full_name),
                focusField = viewModel.focusField
            )

            FormTextField(
                value = viewModel.userInfo.companyName,
                onValueChange = {
                    viewModel.userInfo = viewModel.userInfo.copy(companyName = it)
                },
                label = stringResource(R.string.company_name),
                validator = null,
                isFormSubmit = viewModel.validateForm.value,
            )
            FormTextField(
                value = viewModel.userInfo.email,
                onValueChange = {
                    viewModel.userInfo = viewModel.userInfo.copy(email = it)
                },
                label = stringResource(R.string.email) + " *",
                validator = EmailValidator(),
                isFormSubmit = viewModel.validateForm.value,
                focusKey = stringResource(R.string.email),
                focusField = viewModel.focusField
            )
            FormTextField(
                value = viewModel.userInfo.address,
                onValueChange = {
                    viewModel.userInfo = viewModel.userInfo.copy(address = it)
                },
                label = stringResource(R.string.address) + " *",
                validator = NotEmptyValidator(stringResource(R.string.address)),
                isFormSubmit = viewModel.validateForm.value,
                focusKey = stringResource(R.string.address),
                focusField = viewModel.focusField
            )

            FormDropdown(
                statesListState.statesList,
                selectedOption = viewModel.userInfo.state,
                onOptionSelected = { viewModel.userInfo = viewModel.userInfo.copy(state = it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.state) + " *",
                isLoading = showStatesListLoading.value,
                validator = DropDownValidator(stringResource(R.string.state)),
                focusKey = stringResource(R.string.state),
                focusField = viewModel.focusField,
                showClearButton = true,
                onClearDropDown = { viewModel.userInfo = viewModel.userInfo.copy(state = null) },
                isFormSubmit = viewModel.validateForm.value
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = viewModel.userInfo.city,
                    onValueChange = {
                        viewModel.userInfo = viewModel.userInfo.copy(city = it)
                    },
                    label = stringResource(R.string.city) + " *",
                    modifier = Modifier.weight(1f),
                    validator = NotEmptyValidator(stringResource(R.string.city)),
                    isFormSubmit = viewModel.validateForm.value,
                    focusKey = stringResource(R.string.city),
                    focusField = viewModel.focusField
                )
                FormTextField(
                    value = viewModel.userInfo.zipCode,
                    onValueChange = {
                        viewModel.userInfo = viewModel.userInfo.copy(zipCode = it)
                    },
                    label = stringResource(R.string.zip_code) + " *",
                    modifier = Modifier.weight(1f),
                    validator = ZipCodeValidator(false),
                    isFormSubmit = viewModel.validateForm.value,
                    focusKey = stringResource(R.string.zip_code),
                    focusField = viewModel.focusField,
                    keyboardType = KeyboardType.Number
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = viewModel.userInfo.primaryPhone,
                    onValueChange = {
                        viewModel.userInfo = viewModel.userInfo.copy(primaryPhone = it)
                    },
                    label = stringResource(R.string.primary) + " *",
                    modifier = Modifier.weight(1f),
                    validator = PhoneValidator(),
                    isFormSubmit = viewModel.validateForm.value,
                    visualTransformation = PhoneNumberVisualTransformation(),
                    keyboardType = KeyboardType.Phone,
                    focusKey = stringResource(R.string.primary),
                    focusField = viewModel.focusField,
                )
                FormTextField(
                    value = viewModel.userInfo.secondaryPhone,
                    onValueChange = {
                        viewModel.userInfo = viewModel.userInfo.copy(secondaryPhone = it)
                    },
                    label = stringResource(R.string.secondary),
                    modifier = Modifier.weight(1f),
                    validator = PhoneValidator(true),
                    isFormSubmit = viewModel.validateForm.value,
                    visualTransformation = PhoneNumberVisualTransformation(),
                    keyboardType = KeyboardType.Phone,
                    focusKey = stringResource(R.string.secondary),
                    focusField = viewModel.focusField,
                )
            }
        }
    }
}