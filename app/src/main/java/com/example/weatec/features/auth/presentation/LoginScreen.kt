package com.example.weatec.features.auth.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun LoginScreen(
    navigateToDashboard: () -> Unit,
    navigateToForgotPasswordScreen: () -> Unit
) {

    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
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
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_logo_margin_top)))

                Image(
                    painterResource(R.drawable.logo_drawer),
                    contentDescription = "",
                    modifier = Modifier
                        .height(76.dp)
                        .fillMaxWidth(),
                    contentScale = ContentScale.FillHeight
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_logo_margin_top)))

                AppTextField(
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { email.value = it },
                    placeholder = stringResource(R.string.email),
                    value = email.value
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_between_form_components)))

                AppTextField(
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { password.value = it },
                    placeholder = stringResource(R.string.password),
                    value = password.value,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                AppTextButton(
                    modifier = Modifier
                        .height(25.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(0.dp),
                    text = stringResource(id = R.string.forgot_password_button),
                    onClick = { navigateToForgotPasswordScreen.invoke() }
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

                TonalButton(
                    onClick = { navigateToDashboard.invoke() },
                    modifier = Modifier.height(dimensionResource(id = R.dimen.button_large_height)),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(id = R.drawable.ic_login),
                                modifier = Modifier.size(24.dp),
                                contentDescription = "drawable_icons",
                                tint = MaterialTheme.colorScheme.surface
                            )
                        }
                        Text(
                            text = stringResource(R.string.login),
                            color = MaterialTheme.colorScheme.surface,
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.W700)
                        )
                    }
                }


            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    WeatecTheme {
        LoginScreen({}, {})
    }
}