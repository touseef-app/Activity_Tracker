package com.example.weatec.features.contacts.presentation.contacts_filter_screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneNumberVisualTransformation
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun ContactsFilterScreen(
    viewModel: ContactsFilterViewModel = hiltViewModel(),
    filters: ContactsListFilters,
    onActionClick: (ContactsListFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val filtersState by viewModel.filtersState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.populateFilters(filters)
    }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
        viewModel.onSave()?.let { onActionClick(it) }
    }, secondaryButtonTitle = "Reset", onSecondaryClick = {
        onResetFiltersClick()
    }, onCloseClick = onCloseClick
    ) {
        Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                viewModel.userName.value ?: "",
                { viewModel.userName.value = it.ifEmpty { null } },
                label = stringResource(R.string.full_name) + ":",
            )
            FormTextField(
                viewModel.companyName.value ?: "",
                { viewModel.companyName.value = it.ifEmpty { null } },
                label = stringResource(R.string.company_name) + ":",
            )
            FormTextField(
                viewModel.email.value ?: "",
                { viewModel.email.value = it.ifEmpty { null } },
                label = stringResource(R.string.email) + ":",
                keyboardType = KeyboardType.Email,
                validator = EmailValidator(isNullable = true)
            )

            FormTextField(
                viewModel.address.value ?: "",
                { viewModel.address.value = it.ifEmpty { null } },
                label = stringResource(R.string.address) + ":",
            )

            FormTextField(
                viewModel.city.value ?: "",
                { viewModel.city.value = it.ifEmpty { null } },
                label = stringResource(R.string.city) + ":",
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    viewModel.zip.value ?: "",
                    { viewModel.zip.value = it.ifEmpty { null } },
                    label = stringResource(R.string.zip_code) + ":",
                    modifier = Modifier.weight(1f),
                    validator = ZipCodeValidator(),
                    keyboardType = KeyboardType.Number
                )

                FormDropdown<StateData>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.statesList,
                    selectedOption = viewModel.state.value,
                    onOptionSelected = { viewModel.state.value = it },
                    getLabel = { state -> state.name ?: "" },
                    label = stringResource(R.string.state) + ":",
                    placeholder = "Select...",
                    showClearButton = viewModel.state.value != null,
                    onClearDropDown = { viewModel.state.value = null },
                    validator = null,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    value = viewModel.phone.value ?: "",
                    onValueChange = {
                        viewModel.phone.value = if (it.isEmpty()) null else it
                    },
                    label = stringResource(R.string.phone),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Phone,
                    visualTransformation = PhoneNumberVisualTransformation(),
                    validator = PhoneValidator()
                )
                FormTextField(
                    value = viewModel.cell.value ?: "",
                    onValueChange = {
                        viewModel.cell.value = if (it.isEmpty()) null else it
                    },
                    label = stringResource(R.string.cell),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Phone,
                    visualTransformation = PhoneNumberVisualTransformation(),
                    validator = PhoneValidator()
                )
            }
        }
    }

}


@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        ContactsFilterScreen(
            filters = ContactsListFilters(),
            onActionClick = {},
            onResetFiltersClick = {},
            onCloseClick = {})
    }
}