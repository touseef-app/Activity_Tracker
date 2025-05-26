package com.example.weatec.features.contacts.presentation.contacts_filter_screen


import android.R.attr.digits
import android.R.id.input
import android.opengl.ETC1.isValid
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.PhoneNumberVisualTransformation
import com.example.weatec.core.utils.validatePhoneNumber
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

    var userName by remember { mutableStateOf(filters.userName) }
    var companyName by remember { mutableStateOf(filters.companyName) }
    var email by remember { mutableStateOf(filters.email) }
    var phone by remember { mutableStateOf(filters.phone) }
    var isValidPhone by remember { mutableStateOf(true) }
    var cell by remember { mutableStateOf(filters.cell) }
    var address by remember { mutableStateOf(filters.address) }
    var city by remember { mutableStateOf(filters.city) }
    var state by remember { mutableStateOf(filters.state) }
    var zip by remember { mutableStateOf(filters.zip) }

    // Validates 10-digit numbers
    val phoneNumberRegex = Regex("^\\d{10}$")

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                ContactsListFilters(
                    userName,
                    companyName,
                    email,
                    phone,
                    cell,
                    address,
                    city,
                    state,
                    zip
                )
            )
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                userName ?: "",
                { userName = it.ifEmpty { null } },
                label = stringResource(R.string.full_name) + ":",
            )
            FormTextField(
                companyName ?: "",
                { companyName = it.ifEmpty { null } },
                label = stringResource(R.string.company_name) + ":",
            )
            FormTextField(
                email ?: "",
                { email = it.ifEmpty { null } },
                label = stringResource(R.string.email) + ":",
            )

            FormTextField(
                address ?: "",
                { address = it.ifEmpty { null } },
                label = stringResource(R.string.address) + ":",
            )

            FormTextField(
                city ?: "",
                { city = it.ifEmpty { null } },
                label = stringResource(R.string.city) + ":",
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    zip ?: "",
                    { zip = it.ifEmpty { null } },
                    label = stringResource(R.string.zip_code) + ":",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number
                )

                FormDropdown<StateData>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.statesList,
                    selectedOption = state,
                    onOptionSelected = { state = it },
                    getLabel = { state -> state.name ?: "" },
                    label = stringResource(R.string.state) + ":",
                    placeholder = "Select...",
                    showClearButton = state != null,
                    onClearDropDown = { state = null },
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = phone ?: "",
                    onValueChange = { input ->
                        val (cleaned, isValid) = validatePhoneNumber(input)
                        phone = cleaned
                        isValidPhone = isValid
                    },
                    label = stringResource(R.string.phone),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Phone,
                    visualTransformation = PhoneNumberVisualTransformation()
                )
                FormTextField(
                    value = cell ?: "",
                    onValueChange = { cell = it },
                    label = stringResource(R.string.cell),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Phone,
                    visualTransformation = PhoneNumberVisualTransformation()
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