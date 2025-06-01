package com.example.weatec.features.auth.presentation.forgotpassword

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.DropDownValidator
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.features.auth.data.api.ForgotPasswordRequest
import com.example.weatec.features.auth.data.api.Username
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.ui.theme.WeatecTheme
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun ForgotPassword(
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
    navigateToOtpScreen: (ForgotPasswordInfo) -> Unit,
    onBackPress: () -> Unit
) {
//    val selectedRecoveryOptionText = remember { mutableStateOf("") }
//    val selectedPhoneOptionText = remember { mutableStateOf("") }
//    val email = remember { mutableStateOf("") }
//    val userName = remember { mutableStateOf("") }
    val forgotPassState by viewModel.forgotPassState.collectAsState()


    LaunchedEffect(Unit) {

        snapshotFlow { forgotPassState.sendOtpDataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        navigateToOtpScreen(viewModel.forgotPasswordInfo)
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { forgotPassState.usernameDataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        Log.d("MainClass","DataState.Loading")
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> {
                        Log.d("MainClass","DataState.Success")

                        viewModel.showLoader.value = false
                    }
                    is DataState.Error -> {
                        Log.d("MainClass","DataState.Error = ${dataState.message}")
                        viewModel.showLoader.value = false
                    }
                    else -> {}
                }
            }
    }

    if (viewModel.showLoader.value) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(stringResource(R.string.forgot_password), onLeftClick = onBackPress)
        },
        content = { paddingValues ->
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .padding(
                        start = dimensionResource(R.dimen.padding_20),
                        end = dimensionResource(R.dimen.padding_20)
                    )
                ,
            ) {
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_30)))

                Text(
                    text = stringResource(R.string.forgot_your_password),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                Text(
                    text = stringResource(R.string.enter_the_registered_email_to_receive),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

//                AppDropdown(
//                    options = viewModel.recoveryOptions,
//                    selectedOption = viewModel.forgotPasswordInfo.recoveryOption,
//                    onOptionSelected = { selectedRecoveryOptionText.value = it },
//                    getLabel = { it },
//                    placeholder = stringResource(R.string.select_a_recovery_option),
//                    onClearDropDown = {}
//                )

                FormDropdown(
                    viewModel.recoveryOptions,
                    selectedOption = viewModel.forgotPasswordInfo.recoveryOption,
                    onOptionSelected = { viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(recoveryOption = it) },
                    getLabel = { it },
                    placeholder = stringResource(R.string.select_a_recovery_option),
//                    label = stringResource(R.string.select_a_recovery_option),
//                    isLoading = false,
                    validator = DropDownValidator(stringResource(R.string.select_a_recovery_option)),
                    isFormSubmit = viewModel.validateForm.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

//                AppTextField(
//                    modifier = Modifier.fillMaxWidth(),
//                    onValueChange = { email.value = it },
//                    placeholder = stringResource(R.string.email),
//                    value = email.value
//                )
                if(viewModel.forgotPasswordInfo.recoveryOption == "Email"){
                    FormTextField(
                        value = viewModel.forgotPasswordInfo.email,
                        onValueChange = {
                            viewModel.onEmailChanged(it)
                        },
//                    label = stringResource(R.string.city) + " *",
                        placeholder = stringResource(R.string.email) + " *",
                        validator = EmailValidator(),
                        isFormSubmit = viewModel.validateForm.value,
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

//                AppTextField(
//                    modifier = Modifier.fillMaxWidth(),
//                    onValueChange = { userName.value = it },
//                    placeholder = stringResource(R.string.username),
//                    value = userName.value
//                )
                if (viewModel.forgotPasswordInfo.recoveryOption == "Username"){
                    FormTextField(
                        value = viewModel.forgotPasswordInfo.userName,
                        onValueChange = {
                            viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(userName = it)
                        },
//                    label = stringResource(R.string.city) + " *",
                        placeholder = stringResource(R.string.username) + " *",
                        validator = NotEmptyValidator(stringResource(R.string.username)),
                        isFormSubmit = viewModel.validateForm.value,
                    )
                }else{
                    FormDropdown<Username>(
                        forgotPassState.usernamesList,
                        selectedOption = viewModel.username.value,
                        onOptionSelected = {
                            viewModel.username.value = it
                            viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(userName = it.userName ?: "")
                            viewModel.getPhones()
                                           },
                        getLabel = { it.userName ?: "" },
                        placeholder = stringResource(R.string.username),
                        validator = DropDownValidator(stringResource(R.string.select_a_phone)),
                        isFormSubmit = viewModel.validateForm.value
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

//                AppDropdown(
//                    options = viewModel.phonesList,
//                    selectedOption = selectedPhoneOptionText.value,
//                    onOptionSelected = { selectedPhoneOptionText.value = it },
//                    getLabel = { it },
//                    placeholder = stringResource(R.string.select_a_phone),
//                    onClearDropDown = {}
//                )
               /* FormDropdown(
                    viewModel.phonesList,
                    selectedOption = viewModel.forgotPasswordInfo.phone,
                    onOptionSelected = { viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(phone = it) },
                    getLabel = { it },
                    placeholder = stringResource(R.string.select_a_phone),
//                    label = stringResource(R.string.select_a_phone),
//                    isLoading = false,
                    validator = DropDownValidator(stringResource(R.string.select_a_phone)),
                    isFormSubmit = viewModel.validateForm.value
                )*/

                FormDropdown(
                    forgotPassState.phonesList,
                    selectedOption = viewModel.forgotPasswordInfo.phone,
                    onOptionSelected = { viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(phone = it) },
                    getLabel = { it },
                    placeholder = stringResource(R.string.select_a_phone),
                    validator = DropDownValidator(stringResource(R.string.select_a_phone)),
                    isFormSubmit = viewModel.validateForm.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.forgot_password),
                    onClick = {
                        viewModel.validateForm()
                    }
                )

            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordPreview() {
    WeatecTheme {
        ForgotPassword(viewModel = hiltViewModel(),{}, {})
    }
}

