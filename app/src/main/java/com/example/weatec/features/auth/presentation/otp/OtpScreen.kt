package com.example.weatec.features.auth.presentation.otp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.ui.component.AppFilledButton
import com.example.weatec.ui.component.AppTextButton

@Composable
fun OtpScreen(
    navigateToPasswordResetScreen: () -> Unit,
    onBackPress: () -> Unit
) {

    var otpValue by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                start = dimensionResource(id = R.dimen.padding_20),
                end = dimensionResource(id = R.dimen.padding_20),
            ),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.systemBars))

            NavBar(
                title = stringResource(R.string.verify_otp),
                onLeftClick = { onBackPress.invoke() }
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_30)))

            Text(
                textAlign = TextAlign.Center,
                text = stringResource(R.string.the_verification_code_has_been_sent),
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodyMedium
            )


            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))

            OtpTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_large_height)),
                otpText = otpValue,
                onOtpTextChange = { value, otpInputFilled ->
                    otpValue = value
                }
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))
            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center,
                text = stringResource(R.string.did_not_receive_code),
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

            AppTextButton(
                modifier = Modifier
                    .height(25.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(0.dp),
                text = stringResource(id = R.string.resend),
                onClick = { }
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))

            AppFilledButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_large_height)),
                text = stringResource(id = R.string.verification),
                onClick = { navigateToPasswordResetScreen.invoke() }
            )

        }
    }
}

