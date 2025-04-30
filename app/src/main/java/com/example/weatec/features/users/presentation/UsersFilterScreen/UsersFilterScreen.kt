package com.example.weatec.features.users.presentation.UsersFilterScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.CustomTextField
import com.example.weatec.core.presentation.DropdownOptionPicker
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsersFilterScreen(filters: UsersListFilters, onActionClick: (UsersListFilters) -> Unit, onCloseClick: () -> Unit) {

    var userName by remember { mutableStateOf(filters.userName) }
    var companyName by remember { mutableStateOf(filters.companyName) }
    var selectedUserType by remember { mutableStateOf(filters.selectedUserType) }
    val userTypes = UserType.entries.map { it.name }


    CustomDialog(
        primaryButtonTitle = "Search",
        {
            onActionClick(UsersListFilters(userName, companyName, selectedUserType))
        },
        onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CustomTextField(
                userName,
                { userName = it },
                "Full Name:",
                color = LocalColors.current.dialogColor
            )
            CustomTextField(
                companyName,
                { companyName = it },
                "Company Name:",
                color = LocalColors.current.dialogColor
            )

            DropdownOptionPicker(
                options = userTypes,
                selectedOption = selectedUserType,
                onOptionSelected = { selectedUserType = it },
                label = "User Type:",
                color = LocalColors.current.dialogColor
            )
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        UsersFilterScreen(UsersListFilters(), {}, {})
    }
}