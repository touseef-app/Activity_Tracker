package com.weatec.weatecportalv3.features.auth.presentation.reset_password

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.ConfirmPasswordValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun ResetPassword(
    viewModel: ResetPasswordViewModel = hiltViewModel(),
    token: String,
    onBackPress: () -> Unit
) {

    LaunchedEffect(Unit) {
        viewModel.token = token
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(stringResource(R.string.reset_password), onLeftClick = onBackPress)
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

                FormTextField(
                    value = viewModel.confirmPassword.value,
                    onValueChange = {
                        viewModel.confirmPassword.value = it
                    },
                    placeholder = stringResource(R.string.reenter_password) + " *",
                    validator = ConfirmPasswordValidator(false, viewModel.password.value),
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