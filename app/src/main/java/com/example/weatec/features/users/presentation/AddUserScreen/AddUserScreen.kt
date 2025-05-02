package com.example.weatec.features.users.presentation.AddUserScreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.AppUnderlineButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.users.presentation.component.LoginInformation
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformation
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformation
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import com.example.weatec.ui.component.AppFilledButton
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun AddUserScreen(
    viewModel: AddUserViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAssignContactClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.user_settings), onLeftClick = {
            onBackClick()
        })

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            item {
                Spacer(modifier = Modifier.height(0.dp))
            }

            item {
                PersonalInformation(viewModel.personalInfoViewModel)
            }

            item {
                LoginInformation(viewModel.loginInfoViewModel)
            }

            item {
                OtherInformation(viewModel.otherInfoViewModel)
            }

            item {
                ContactsList(onAssignContactClick)
            }

            item {
                AppFilledButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.save)
                ) {

                }
            }

            item {
                Spacer(modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)))
            }
        }
    }
}

@Composable
private fun ContactsList(onAssignContactClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Text(
            stringResource(R.string.contacts),
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
        )

        ContactsListRow("Primary*", onAssignContactClick)
        ContactsListRow("Secondary", onAssignContactClick)
        ContactsListRow("Home Deacon", onAssignContactClick)
        ContactsListRow("WMRC", onAssignContactClick)
        ContactsListRow("Weatec Deacon", onAssignContactClick)
        ContactsListRow("Bill Contacts", onAssignContactClick)

    }
}

@Composable
private fun ContactsListRow(text: String, onAssignContactClick: (String) -> Unit) {
    CustomElevatedCard{
        Row(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_cards_content))
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = LocalColors.current.textFieldHint
                )
            )

            AppUnderlineButton(
                text = stringResource(R.string.update),
                style = TextStyle(
                    fontSize = 12.sp
                )
            ) {
                onAssignContactClick(text)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        AddUserScreen()
    }
}