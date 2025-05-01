package com.example.weatec.features.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.ui.component.AppDropdown
import com.example.weatec.ui.component.AppFilledButton

@Composable
fun ForgotPassword(
    navigateToOtpScreen: () -> Unit,
    onBackPress: () -> Unit
) {
    val selectedRecoveryOptionText = remember { mutableStateOf("") }
    val selectedPhoneOptionText = remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
//            .padding(
//                start = dimensionResource(id = R.dimen.padding_20),
//                end = dimensionResource(id = R.dimen.padding_20),
//            )
        ,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.systemBars))

//            TopBar(
//                text = stringResource(R.string.forgot_password),
//                onBackPress = { onBackPress.invoke() }
//            )
            NavBar(stringResource(R.string.forgot_password), onLeftClick = onBackPress)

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

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))

            AppDropdown(
                options = listOf("Email", "Phone"),
                selectedOption = selectedRecoveryOptionText.value,
                onOptionSelected = { selectedRecoveryOptionText.value = it},
                placeholder = "Select a recovery option",
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

            AppTextField(
                modifier = Modifier.fillMaxWidth(),
                onValueChange = { newValue -> },
                placeholder = "Email",
                value = ""
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))

            AppTextField(
                modifier = Modifier.fillMaxWidth(),
                onValueChange = { newValue -> },
                placeholder = "Username",
                value = ""
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

            AppDropdown(
                options = listOf("717 821-0659", "717 821-0659"),
                selectedOption = selectedPhoneOptionText.value,
                onOptionSelected = { selectedPhoneOptionText.value = it},
                placeholder = "Select a phone",
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

            AppFilledButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_large_height)),
                text = stringResource(id = R.string.forgot_password),
                onClick = { navigateToOtpScreen.invoke() }
            )

        }
    }
}

