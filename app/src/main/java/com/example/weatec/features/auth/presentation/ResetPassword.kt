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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.weatec.R
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.ui.component.AppFilledButton
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun ResetPassword(
    navigateToLoginScreen: () -> Unit,
    onBackPress: () -> Unit
) {

    val password = remember { mutableStateOf("") }
    val confirmPassword = remember { mutableStateOf("") }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.systemBars))
                NavBar(stringResource(R.string.reset_password), onLeftClick = onBackPress)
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

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.screen_margin_large)))

                AppTextField(
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { password.value = it },
                    placeholder = stringResource(R.string.password),
                    value = password.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                AppTextField(
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { confirmPassword.value = it },
                    placeholder = stringResource(R.string.reenter_password),
                    value = confirmPassword.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(id = R.dimen.button_large_height)),
                    text = stringResource(id = R.string.reset_password),
                    onClick = {
                        navigateToLoginScreen()
                    }
                )

            }
        }
    )
}


@Preview(showBackground = true)
@Composable
private fun ResetPasswordPreview() {
    WeatecTheme {
        ResetPassword({}, {})
    }
}