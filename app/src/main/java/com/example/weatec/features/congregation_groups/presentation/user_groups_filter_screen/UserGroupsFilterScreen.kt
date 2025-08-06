package com.example.weatec.features.congregation_groups.presentation.user_groups_filter_screen


import android.R.attr.name
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneNumberVisualTransformation
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.core.data.StateData
import com.example.weatec.features.congregation_groups.data.UserGroupsFilters
import com.example.weatec.features.contacts.presentation.contacts_filter_screen.ContactsFilterScreen
import com.example.weatec.features.contacts.presentation.contacts_filter_screen.ContactsFilterViewModel
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UserGroupsFilterScreen(
    filters: UserGroupsFilters,
    onActionClick: (UserGroupsFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val name = remember { mutableStateOf(filters.name) }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(filters.copy(name = name.value))
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
//            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                name.value ?: "",
                { name.value = it.ifEmpty { null } },
                label = stringResource(R.string.name) + ":",
            )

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