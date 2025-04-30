package com.example.weatec.features.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.features.auth.presentation.component.AuthTextField
import com.example.weatec.ui.component.AppFilledButton
import com.example.weatec.ui.component.TopBar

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

            TopBar(
                text = stringResource(R.string.reset_password),
                onBackPress = { onBackPress.invoke() }
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.login_margin_top)))

            AuthTextField(
                modifier = Modifier.fillMaxWidth(),
                callBack = {newValue -> },
                placeHolderText = stringResource(R.string.password),
                value = ""
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_10)))

            AuthTextField(
                modifier = Modifier.fillMaxWidth(),
                callBack = {newValue -> },
                placeHolderText = stringResource(R.string.reenter_password),
                value = ""
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_20)))

            AppFilledButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_large_height)),
                text = stringResource(id = R.string.reset_password),
                onClick = {  }
            )

        }
    }
}

