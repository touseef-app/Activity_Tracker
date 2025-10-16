package com.weatec.weatecportalv3.features.users.presentation.users_filter_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.core.presentation.CustomDialog
import com.weatec.weatecportalv3.features.users.data.UsersListFilters
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun UsersFilterScreen(
    viewModel: UsersFilterViewModel = hiltViewModel(),
    filters: UsersListFilters,
    onActionClick: (UsersListFilters) -> Unit,
    onCloseClick: () -> Unit) {

    val filtersState by viewModel.filtersState.collectAsState()

    var userName by remember { mutableStateOf(filters.userName) }
    var companyName by remember { mutableStateOf(filters.companyName) }
    var selectedUserType = remember { mutableStateOf(filters.selectedUserType) }
//    val userTypes = UserType.entries.map { it.name }


    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search),
        onPrimaryClick = {
            onActionClick(UsersListFilters(userName, companyName, selectedUserType.value))
        },
        onCloseClick = onCloseClick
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

            FormDropdown<Role>(
                options = filtersState.rolesList/*userTypes*/,
                selectedOption = selectedUserType.value,
                onOptionSelected = { selectedUserType.value = it },
                getLabel = { userType -> userType.name ?: "" },
                label = stringResource(R.string.user_type) + ":",
                placeholder = "Select...",
                showClearButton = selectedUserType.value != null,
                onClearDropDown = { selectedUserType.value = null },
                validator = null,
            )
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        UsersFilterScreen(filters = UsersListFilters(), onActionClick = {}, onCloseClick = {})
    }
}