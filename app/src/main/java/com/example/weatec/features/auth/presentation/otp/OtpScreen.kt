package com.example.weatec.features.auth.presentation.otp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.features.auth.presentation.forgotpassword.ForgotPasswordViewModel
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun OtpScreen(
    viewModel: VerifyOtpViewModel = hiltViewModel(),
    sendOtpRequest: ForgotPasswordInfo,
    navigateToPasswordResetScreen: (String) -> Unit,
    onBackPress: () -> Unit
) {

    var otpValue by remember { mutableStateOf("") }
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
                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        navigateToPasswordResetScreen("")
                    }
                    else -> {}
                }
            }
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
                    otpText = otpValue,
                    onOtpTextChange = { value, otpInputFilled ->
                        otpValue = value
                    }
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
                    onClick = {  }
                )

            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun OtpScreenPreview() {
    WeatecTheme {
        OtpScreen(viewModel = hiltViewModel(), ForgotPasswordInfo(),{}, {})
    }
}
