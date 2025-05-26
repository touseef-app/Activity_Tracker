package com.example.weatec.features.contacts.presentation.new_contact_screen

import android.R.attr.value
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.TextFieldWithValidation
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun NewContactScreen(
    viewModel: NewContactScreenViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {
    val isSubmitted = remember { mutableStateOf(false) }
    val isLoadingStates = remember { mutableStateOf(false) }
    val isAddingContact = remember { mutableStateOf(false) }
    val addNewContactState by viewModel.addNewContactState.collectAsState()

    LaunchedEffect(Unit) {

        snapshotFlow { addNewContactState.statesListState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        isLoadingStates.value = true
                    }

                    is DataState.Success -> {
                        isLoadingStates.value = false
                    }

                    is DataState.Error -> {
                        isLoadingStates.value = false
                    }
                }
            }
    }
    LaunchedEffect(Unit) {

        snapshotFlow { addNewContactState.addContactsState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        isAddingContact.value = true
                    }

                    is DataState.Success -> {
                        isAddingContact.value = false
                    }

                    is DataState.Error -> {
                        isAddingContact.value = false
                    }
                }
            }
    }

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
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                item {}

                item {
                    TextFieldWithValidation(
                        value = viewModel.contactInfo.fullName ?: "",
                        onValueChange = {
                            viewModel.contactInfo = viewModel.contactInfo.copy(fullName = it)
                        },
                        validationRule = { viewModel.requiredFieldValidation(it) },
                        isFormSubmit = isSubmitted.value,
                        label = stringResource(R.string.full_name),
                    )
                }

                item {
                    TextFieldWithValidation(
                        value = viewModel.contactInfo.companyName ?: "",
                        onValueChange = {
                            viewModel.contactInfo = viewModel.contactInfo.copy(companyName = it)
                        },
                        validationRule = { viewModel.requiredFieldValidation(it) },
                        isFormSubmit = isSubmitted.value,
                        label = stringResource(R.string.company_name)
                    )
                }

                item {
                    TextFieldWithValidation(
                        value = viewModel.contactInfo.email ?: "",
                        onValueChange = {
                            viewModel.contactInfo = viewModel.contactInfo.copy(email = it)
                        },
                        validationRule = { viewModel.requiredFieldValidation(it) },
                        isFormSubmit = isSubmitted.value,
                        label = stringResource(R.string.email)
                    )
                }

                item {
                    TextFieldWithValidation(
                        value = viewModel.contactInfo.alternateEmail ?: "",
                        onValueChange = {
                            viewModel.contactInfo = viewModel.contactInfo.copy(alternateEmail = it)
                        },
                        validationRule = { viewModel.requiredFieldValidation(it) },
                        isFormSubmit = isSubmitted.value,
                        isPassword = true,
                        label = stringResource(R.string.alternate_email)
                    )
                }

                item {
                    TextFieldWithValidation(
                        value = viewModel.contactInfo.address ?: "",
                        onValueChange = {
                            viewModel.contactInfo = viewModel.contactInfo.copy(address = it)
                        },
                        validationRule = { viewModel.requiredFieldValidation(it) },
                        isFormSubmit = isSubmitted.value,
                        isPassword = true,
                        label = stringResource(R.string.address)
                    )
                }

                item {
                    TextFieldWithValidation(
                        value = viewModel.contactInfo.city,
                        onValueChange = {
                            viewModel.contactInfo = viewModel.contactInfo.copy(city = it)
                        },
                        validationRule = { viewModel.requiredFieldValidation(it) },
                        isFormSubmit = isSubmitted.value,
                        isPassword = true,
                        label = stringResource(R.string.city)
                    )
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextFieldWithValidation(
                            modifier = Modifier.weight(1f),
                            value = viewModel.contactInfo.zipCode,
                            onValueChange = {
                                viewModel.contactInfo = viewModel.contactInfo.copy(zipCode = it)
                            },
                            validationRule = { viewModel.requiredFieldValidation(it) },
                            isFormSubmit = isSubmitted.value,
                            isPassword = true,
                            label = stringResource(R.string.zip_code)
                        )

                        FormDropdown<StateData>(
                            addNewContactState.statesList,
                            selectedOption = viewModel.contactInfo.state,
                            onOptionSelected = {
                                viewModel.contactInfo = viewModel.contactInfo.copy(state = it)
                            },
                            getLabel = { it.name ?: "" },
                            label = stringResource(R.string.state),
                            isLoading = addNewContactState.statesListState == DataState.Loading,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextFieldWithValidation(
                            modifier = Modifier.weight(1f),
                            value = viewModel.contactInfo.primaryPhone ?: "",
                            onValueChange = {
                                viewModel.contactInfo =
                                    viewModel.contactInfo.copy(primaryPhone = it)
                            },
                            validationRule = { viewModel.requiredFieldValidation(it) },
                            isFormSubmit = isSubmitted.value,
                            isPassword = true,
                            label = stringResource(R.string.phone)
                        )
                        TextFieldWithValidation(
                            modifier = Modifier.weight(1f),
                            value = viewModel.contactInfo.secondaryPhone ?: "",
                            onValueChange = {
                                viewModel.contactInfo =
                                    viewModel.contactInfo.copy(secondaryPhone = it)
                            },
                            validationRule = { viewModel.requiredFieldValidation(it) },
                            isFormSubmit = isSubmitted.value,
                            isPassword = true,
                            label = stringResource(R.string.cell)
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
                viewModel.addNewContact()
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