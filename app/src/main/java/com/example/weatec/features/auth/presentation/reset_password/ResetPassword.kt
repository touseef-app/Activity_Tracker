package com.example.weatec.features.auth.presentation.reset_password

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.ConfirmPasswordValidator
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.features.auth.presentation.forgotpassword.ForgotPasswordViewModel
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun ResetPassword(
    viewModel: ResetPasswordViewModel = hiltViewModel(),
    token: String,
    onBackPress: () -> Unit
) {

    LaunchedEffect(Unit) {
        viewModel.token = token
    }
//    val password = remember { mutableStateOf("") }
//    val confirmPassword = remember { mutableStateOf("") }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
//            Column {
//                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.systemBars))
                NavBar(stringResource(R.string.reset_password), onLeftClick = onBackPress)
//            }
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

//                AppTextField(
//                    modifier = Modifier.fillMaxWidth(),
//                    onValueChange = { password.value = it },
//                    placeholder = stringResource(R.string.password),
//                    value = password.value
//                )
                FormTextField(
                    value = viewModel.password.value,
                    onValueChange = {
                        viewModel.password.value = it
                    },
                    placeholder = stringResource(R.string.password) + " *",
                    validator = NotEmptyValidator(stringResource(R.string.password)),
                    isFormSubmit = viewModel.validateForm.value,
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

//                AppTextField(
//                    modifier = Modifier.fillMaxWidth(),
//                    onValueChange = { confirmPassword.value = it },
//                    placeholder = stringResource(R.string.reenter_password),
//                    value = confirmPassword.value
//                )
                FormTextField(
                    value = viewModel.confirmPassword.value,
                    onValueChange = {
                        viewModel.confirmPassword.value = it
                    },
                    placeholder = stringResource(R.string.reenter_password) + " *",
                    validator = ConfirmPasswordValidator(viewModel.password.value),
                    isFormSubmit = viewModel.validateForm.value,
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.reset_password),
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
private fun ResetPasswordPreview() {
    WeatecTheme {
        ResetPassword(hiltViewModel(), "", {})
    }
}