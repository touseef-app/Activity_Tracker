package com.example.weatec.features.users.presentation.UsersFilterScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.ui.component.AppTextField
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.ui.component.AppDropdown
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UsersFilterScreen(filters: UsersListFilters, onActionClick: (UsersListFilters) -> Unit, onCloseClick: () -> Unit) {

    var userName by remember { mutableStateOf(filters.userName) }
    var companyName by remember { mutableStateOf(filters.companyName) }
    var selectedUserType = remember { mutableStateOf(filters.selectedUserType) }
    val userTypes = UserType.entries.map { it.name }


    CustomDialog(
        primaryButtonTitle = "Search",
       onPrimaryClick =  {
            onActionClick(UsersListFilters(userName, companyName, selectedUserType.value))
        },
        onCloseClick =  onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            AppTextField(
                userName,
                { userName = it },
                stringResource(R.string.full_name)+ ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                )
            )
            AppTextField(
                companyName,
                { companyName = it },
                stringResource(R.string.company_name) + ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                )
            )

            AppDropdown(
                options = userTypes,
                selectedOption = selectedUserType.value,
                onOptionSelected = { selectedUserType.value = it },
                label = stringResource(R.string.user_type) + ":",
                borderColor = LocalColors.current.dialogColor,
                textStyle = TextStyle(
                    color = LocalColors.current.dialogColor
                )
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