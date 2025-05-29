package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.ui.theme.primaryFontFamily
import com.example.weatec.R
import androidx.compose.ui.text.TextStyle
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.presentation.AppUnderlineButton
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.TextFieldWithValidation

@Composable
fun LoginInformation(
    viewModel: LoginInformationViewModel,
    onSubmit: () -> Unit
) {
    val isSubmitted = remember { mutableStateOf(false) }
    val showUserTypesListLoading = remember { mutableStateOf(false) }
    val userTypesListState by viewModel.userTypesListState.collectAsState()

    LaunchedEffect(Unit) {

        snapshotFlow { userTypesListState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showUserTypesListLoading.value = true
                    }
                    is DataState.Success -> {
                        showUserTypesListLoading.value = false
                    }
                    is DataState.Error -> {
                        showUserTypesListLoading.value = false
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
                stringResource(R.string.login_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            TextFieldWithValidation(
                value = viewModel.loginInfo.userName,
                onValueChange = { viewModel.loginInfo = viewModel.loginInfo.copy(userName = it) },
                label = stringResource(R.string.user_name),
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value,
            )
            TextFieldWithValidation(
                value = viewModel.loginInfo.password,
                onValueChange = { viewModel.loginInfo = viewModel.loginInfo.copy(password = it) },
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value,
                label = stringResource(R.string.password),
                isPassword = true
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround//spacedBy(10.dp)
            ) {

                AppUnderlineButton(
                    text = stringResource(R.string.insert_random_password),
                ) {

                }
                AppUnderlineButton(
                    text = stringResource(R.string.email_new_password),
                ) {

                }
            }

            TextFieldWithValidation(
                value = viewModel.loginInfo.confirmPassword,
                onValueChange = { viewModel.loginInfo = viewModel.loginInfo.copy(confirmPassword = it) },
                validationRule = { viewModel.confirmPasswordValidation(it, viewModel.loginInfo.password)},
                isFormSubmit = isSubmitted.value,
                label = stringResource(R.string.confirm_password),
                isPassword = true
            )

            FormDropdown<Role>(
                userTypesListState.userTypesList,
                selectedOption = viewModel.loginInfo.userType,
                onOptionSelected = { viewModel.loginInfo = viewModel.loginInfo.copy(userType = it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.state),
                isLoading = showUserTypesListLoading.value
            )

            TextFieldWithValidation(
                value = viewModel.loginInfo.loginMonthLoginHistory,
                onValueChange = { viewModel.loginInfo = viewModel.loginInfo.copy(loginMonthLoginHistory = it) },
                validationRule = { viewModel.requiredFieldValidation(it)},
                isFormSubmit = isSubmitted.value,
                label = stringResource(R.string.logins_last_30_days),
                isEnabled = false
            )

        }
    }
}