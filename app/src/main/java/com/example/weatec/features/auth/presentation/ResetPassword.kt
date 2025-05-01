package com.example.weatec.features.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.weatec.R
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.ui.component.AppFilledButton

@Composable
fun ResetPassword(
    navigateToLoginScreen: () -> Unit,
    onBackPress: () -> Unit
) {
    val context = LocalContext.current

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
                title = stringResource(R.string.reset_password),
                onLeftClick = { onBackPress.invoke() }
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))

            AppTextField(
                modifier = Modifier.fillMaxWidth(),
                onValueChange = {newValue -> },
                placeholder = stringResource(R.string.password),
                value = ""
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

            AppTextField(
                modifier = Modifier.fillMaxWidth(),
                onValueChange = {newValue -> },
                placeholder = stringResource(R.string.reenter_password),
                value = ""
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
}

