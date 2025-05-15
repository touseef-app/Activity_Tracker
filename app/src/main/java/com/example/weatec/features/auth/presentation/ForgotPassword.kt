package com.example.weatec.features.auth.presentation

import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.weatec.R
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.AppDropdown
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun ForgotPassword(
    navigateToOtpScreen: () -> Unit,
    onBackPress: () -> Unit
) {
    val selectedRecoveryOptionText = remember { mutableStateOf("") }
    val selectedPhoneOptionText = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val userName = remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.systemBars))
                NavBar(stringResource(R.string.forgot_password), onLeftClick = onBackPress)
            }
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
                    text = stringResource(R.string.forgot_your_password),
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                Text(
                    text = stringResource(R.string.enter_the_registered_email_to_receive),
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

                AppDropdown(
                    options = listOf("Email", "Phone"),
                    selectedOption = selectedRecoveryOptionText.value,
                    onOptionSelected = { selectedRecoveryOptionText.value = it },
                    getLabel = { it },
                    placeholder = stringResource(R.string.select_a_recovery_option),
                    onClearDropDown = {}
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                AppTextField(
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { email.value = it },
                    placeholder = stringResource(R.string.email),
                    value = email.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

                AppTextField(
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { userName.value = it },
                    placeholder = stringResource(R.string.username),
                    value = userName.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                AppDropdown(
                    options = listOf("717 821-0659", "717 821-0659"),
                    selectedOption = selectedPhoneOptionText.value,
                    onOptionSelected = { selectedPhoneOptionText.value = it },
                    getLabel = { it },
                    placeholder = stringResource(R.string.select_a_phone),
                    onClearDropDown = {}
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.forgot_password),
                    onClick = { navigateToOtpScreen.invoke() }
                )

            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordPreview() {
    WeatecTheme {
        ForgotPassword({}, {})
    }
}

