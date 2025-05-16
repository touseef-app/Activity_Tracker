package com.example.weatec.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.ui.theme.primaryFontFamily
import com.example.weatec.R
import androidx.compose.ui.text.TextStyle
import com.example.weatec.core.presentation.AppUnderlineButton
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.features.devices.data.DropdownItem

@Composable
fun LoginInformation(viewModel: LoginInformationViewModel) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.login_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            )

            FormTextField(
                value = viewModel.userName.value,
                onValueChange = { viewModel.userName.value = it },
                label = stringResource(R.string.user_name),
            )
            FormTextField(
                value = viewModel.password.value,
                onValueChange = { viewModel.password.value = it },
                label = stringResource(R.string.password),
                isPassword = true
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround//spacedBy(10.dp)
            ) {

                AppUnderlineButton(
                    text = stringResource(R.string.insert_random_password),
                ) {

                }
                AppUnderlineButton(
                    text = stringResource(R.string.email_new_password),
                ) {

                }
            }

            FormTextField(
                value = viewModel.confirmPassword.value,
                onValueChange = { viewModel.confirmPassword.value = it },
                label = stringResource(R.string.confirm_password),
                isPassword = true
            )

            val userTypes = UserType.entries.map { it.name }
            FormDropdown(
                userTypes,
                selectedOption = viewModel.userType.value,
                onOptionSelected = { viewModel.userType.value = it },
                getLabel = { it },
                label = stringResource(R.string.user_type),
            )

            FormTextField(
                value = "",
                onValueChange = { },
                label = stringResource(R.string.logins_last_30_days),
                isEnabled = false
            )

        }
    }
}