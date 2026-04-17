package com.weatec.weatecportalv3.features.auth.presentation.reset_password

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.ConfirmPasswordValidator
import com.weatec.weatecportalv3.core.utils.PasswordValidator
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun ResetPasswordScreen(
    viewModel: ResetPasswordViewModel = hiltViewModel(),
    token: String,
    navigateToLoginScreen: () -> Unit,
    onBackPress: () -> Unit
) {
    val context = LocalContext.current
    val resetPasswordState by viewModel.resetPassState.collectAsState()

    LaunchedEffect(Unit) {

        snapshotFlow { resetPasswordState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                        navigateToLoginScreen()
                        viewModel.updateResetPassState(DataState.Idle)
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                        viewModel.updateResetPassState(DataState.Idle)
                    }
                    else -> {}
                }
            }
    }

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
                    validator = PasswordValidator(false,stringResource(R.string.password)),
                    isFormSubmit = viewModel.validateForm.value,
                    keyboardAction = ImeAction.Next,
                    focusKey = stringResource(R.string.password),
                    focusField = viewModel.focusField,
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

                FormTextField(
                    value = viewModel.confirmPassword.value,
                    onValueChange = {
                        viewModel.confirmPassword.value = it
                    },
                    placeholder = stringResource(R.string.reenter_password) + " *",
                    validator = ConfirmPasswordValidator(/*false, */viewModel.password.value),
                    isFormSubmit = viewModel.validateForm.value,
                    focusKey = stringResource(R.string.reenter_password),
                    focusField = viewModel.focusField,
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.reset_password),
                    onClick = {
                        viewModel.validateForm(context)
                    }
                )

            }
        }
    )
}


@Preview(showBackground = true)
@Composable
private fun ResetPasswordScreenPreview() {
    WeatecTheme {
        ResetPasswordScreen(hiltViewModel(), "", {},{})
    }
}