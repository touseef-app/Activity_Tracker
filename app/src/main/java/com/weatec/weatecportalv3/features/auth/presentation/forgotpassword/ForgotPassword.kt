package com.weatec.weatecportalv3.features.auth.presentation.forgotpassword


import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.features.auth.data.api.PhoneDetail
import com.weatec.weatecportalv3.features.auth.data.api.Username
import com.weatec.weatecportalv3.features.auth.domain.ForgotPasswordInfo
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun ForgotPassword(
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
    navigateToOtpScreen: (ForgotPasswordInfo) -> Unit,
    onBackPress: () -> Unit
) {
    val context = LocalContext.current
    val forgotPassState by viewModel.forgotPassState.collectAsState()


    LaunchedEffect(Unit) {

        snapshotFlow { forgotPassState.sendOtpDataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                        navigateToOtpScreen(viewModel.forgotPasswordInfo)
                        viewModel.updateSendOtpState(DataState.Idle)
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                        viewModel.updateSendOtpState(DataState.Idle)
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { forgotPassState.usernameDataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> { }
                    is DataState.NoDataFound -> {
                        AppToast.makeText(context, "Username not found.", Toast.LENGTH_SHORT).show()
                    }
                    is DataState.Error -> {
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { forgotPassState.phonesListState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> { }
                    is DataState.Success -> { }
                    is DataState.Error -> {
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }


    if (viewModel.showLoader.value) {
        ProgressDialog()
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

                FormDropdown(
                    viewModel.recoveryOptions,
                    selectedOption = viewModel.forgotPasswordInfo.recoveryOption,
                    onOptionSelected = {
                        if (viewModel.forgotPasswordInfo.recoveryOption != it) {
                            viewModel.updateUsernamesState(DataState.Success, emptyList())
                            viewModel.updatePhonesState(DataState.Success, emptyList())
                            viewModel.username.value = null
                            viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(
                                recoveryOption = it,
                                email = "",
                                userName = "",
                                phone = null
                            )
                        }
                    },
                    getLabel = { it },
                    placeholder = stringResource(R.string.select_a_recovery_option),
                    showClearButton = true,
                    onClearDropDown = {
                        viewModel.forgotPasswordInfo =
                            viewModel.forgotPasswordInfo.copy(recoveryOption = null, email = "")
                    },
                    validator = DropDownValidator(stringResource(R.string.select_a_recovery_option)),
                    isFormSubmit = viewModel.validateForm.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                if(viewModel.forgotPasswordInfo.recoveryOption == "Email"){
                    FormTextField(
                        value = viewModel.forgotPasswordInfo.email ?: "",
                        onValueChange = {
                            viewModel.onEmailChanged(it)
                        },
                        placeholder = stringResource(R.string.email) + " *",
                        validator = EmailValidator(),
                        isFormSubmit = viewModel.validateForm.value,
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

                if (viewModel.forgotPasswordInfo.recoveryOption == "Username" || viewModel.forgotPasswordInfo.recoveryOption.isNullOrEmpty()){
                    FormTextField(
                        value = viewModel.forgotPasswordInfo.userName ?: "",
                        onValueChange = {
                            viewModel.onUsernameChanged(it)
                        },
                        placeholder = stringResource(R.string.username) + " *",
                        validator = NotEmptyValidator(stringResource(R.string.username)),
                        isFormSubmit = viewModel.validateForm.value,
                    )
                }else{
                    FormDropdown<Username>(
                        forgotPassState.usernamesList,
                        selectedOption = viewModel.username.value,
                        onOptionSelected = { selectedValue ->
                            if (viewModel.forgotPasswordInfo.userName != selectedValue.userName) {
                                viewModel.username.value = selectedValue
                                viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(
                                    userName = selectedValue.userName ?: "", phone = null
                                )
                                viewModel.getPhones()
                            }
                        },
                        getLabel = { it.userName ?: "" },
                        placeholder = stringResource(R.string.username),
                        isLoading = viewModel.isLoadingUsername.value,
                        validator = DropDownValidator(stringResource(R.string.select_a_phone)),
                        isFormSubmit = viewModel.validateForm.value
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))


                FormDropdown<PhoneDetail>(
                    forgotPassState.phonesList,
                    selectedOption = viewModel.forgotPasswordInfo.phone,
                    onOptionSelected = {
                        viewModel.forgotPasswordInfo = viewModel.forgotPasswordInfo.copy(phone = it)
                    },
                    getLabel = { it.phoneValue ?: "" },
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
        ForgotPassword(viewModel = hiltViewModel(), {}, {})
    }
}

