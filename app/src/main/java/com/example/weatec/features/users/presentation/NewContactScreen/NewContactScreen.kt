package com.example.weatec.features.users.presentation.NewContactScreen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.users.presentation.AddUserScreen.AddUserScreen
import com.example.weatec.features.users.presentation.AssignContactScreen.ContactInfoCard
import com.example.weatec.features.users.presentation.component.FormDropdown
import com.example.weatec.features.users.presentation.component.FormTextField
import com.example.weatec.ui.component.AppFilledButton
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun NewContactScreen(
    viewModel: NewContactScreenViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.enter_new_contact), onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            LazyColumn(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
            ) {

                item {}

                item {
                    FormTextField(
                        value = viewModel.fullName.value,
                        onValueChange = { viewModel.fullName.value = it },
                        placeholder = stringResource(R.string.full_name),
                    )
                }

                item {
                    FormTextField(
                        value = viewModel.companyName.value,
                        onValueChange = { viewModel.companyName.value = it },
                        placeholder = stringResource(R.string.company_name),
                    )
                }

                item {
                    FormTextField(
                        value = viewModel.email.value,
                        onValueChange = { viewModel.email.value = it },
                        placeholder = stringResource(R.string.email),
                    )
                }

                item {
                    FormTextField(
                        value = viewModel.alternateEmail.value,
                        onValueChange = { viewModel.alternateEmail.value = it },
                        placeholder = stringResource(R.string.alternate_email),
                    )
                }

                item {
                    FormTextField(
                        value = viewModel.address.value,
                        onValueChange = { viewModel.address.value = it },
                        placeholder = stringResource(R.string.address),
                    )
                }

                item {
                    FormDropdown(
                        listOf("asd", "asd"),
                        value = viewModel.state.value,
                        onValueChange = { viewModel.state.value = it },
                        placeholder = stringResource(R.string.state),
                    )
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormTextField(
                            value = viewModel.city.value,
                            onValueChange = { viewModel.city.value = it },
                            placeholder = stringResource(R.string.city),
                            modifier = Modifier.weight(1f)
                        )
                        FormTextField(
                            value = viewModel.zipCode.value,
                            onValueChange = { viewModel.zipCode.value = it },
                            placeholder = stringResource(R.string.zip_code),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormTextField(
                            value = viewModel.primaryPhone.value,
                            onValueChange = { viewModel.primaryPhone.value = it },
                            placeholder = stringResource(R.string.primary_phone),
                            modifier = Modifier.weight(1f)
                        )
                        FormTextField(
                            value = viewModel.secondaryPhone.value,
                            onValueChange = { viewModel.secondaryPhone.value = it },
                            placeholder = stringResource(R.string.secondary_phone),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {}
            }

            AppFilledButton(
                text = stringResource(id = R.string.save),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.padding_between_content))
            ) {

            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        NewContactScreen()
    }
}