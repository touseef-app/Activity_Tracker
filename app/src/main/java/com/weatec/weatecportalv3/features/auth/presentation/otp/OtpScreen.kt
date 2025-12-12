package com.weatec.weatecportalv3.features.auth.presentation.otp


import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppTextButton
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.OtpValidator
import com.weatec.weatecportalv3.features.auth.domain.ForgotPasswordInfo
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun OtpScreen(
    viewModel: VerifyOtpViewModel = hiltViewModel(),
    sendOtpRequest: ForgotPasswordInfo,
//    navigateToPasswordResetScreen: (String) -> Unit,
    navigateToLoginScreen: () -> Unit,
    onBackPress: () -> Unit
) {

    val context = LocalContext.current
    val verifyOtpState by viewModel.verifyOtpState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.forgotPasswordInfo = sendOtpRequest
    }
    LaunchedEffect(Unit) {

        snapshotFlow { verifyOtpState.reSendOtpDataState }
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
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { verifyOtpState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
//                        navigateToPasswordResetScreen("") / for now user will reset password via link shared on his email address
                        navigateToLoginScreen()
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { verifyOtpState.reSendOtpDataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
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
            NavBar(stringResource(R.string.verify_otp), onLeftClick = onBackPress)
        },
        content = { paddingValues ->
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .padding(
                        start = dimensionResource(R.dimen.padding_20),
                        end = dimensionResource(R.dimen.padding_20)
                    ),
            ) {
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_30)))

                Text(
                    textAlign = TextAlign.Center,
                    text = stringResource(R.string.the_verification_code_has_been_sent),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )


                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

                OtpTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    otpText = viewModel.otpValue.value,
                    onOtpTextChange = { value, otpInputFilled ->
                        viewModel.otpValue.value = value
                    },
                    isFormSubmit = viewModel.validateForm.value,
                    validator = OtpValidator(),
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))
                Text(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    text = stringResource(R.string.did_not_receive_code),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                /*if (viewModel.isTimerRunning.value) {
                    Text(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        text = "Resend OTP in 00:${viewModel.timerSeconds.intValue.toString().padStart(2, '0')}",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    AppTextButton(
                        modifier = Modifier
                            .height(25.dp)
                            .align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(0.dp),
                        text = stringResource(id = R.string.resend),
                        onClick = {
                            viewModel.resendOtp()
                        }
                    )
                }*/
                AppTextButton(
                    modifier = Modifier
                        .height(25.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(0.dp),
                    text = stringResource(id = R.string.resend),
                    onClick = {
                        viewModel.resendOtp()
                    }
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.verification),
                    onClick = {
                        viewModel.verifyOtp()
                    }
                )

            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun OtpScreenPreview() {
    WeatecTheme {
        OtpScreen(viewModel = hiltViewModel(), ForgotPasswordInfo(), {}, {})
    }
}
