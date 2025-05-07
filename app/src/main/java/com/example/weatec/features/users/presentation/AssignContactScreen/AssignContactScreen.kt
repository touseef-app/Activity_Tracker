package com.example.weatec.features.users.presentation.AssignContactScreen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun AssignContactScreen(
    viewModel: AssignContactScreenViewModel = hiltViewModel(),
    contactLabel: String,
    onBackClick: () -> Unit = {},
    onAddNewClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val selectedUser = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.add_contact), onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_screens)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            Text(
                "Select a $contactLabel contact or Click New",
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                ),
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item {}

                val users = viewModel.users.value
                items(users) { item ->
                    ContactInfoCard(item, selectedUser.value == item.name) {
                        if (selectedUser.value != item.name) {
                            selectedUser.value = item.name
                        } else {
                            selectedUser.value = ""
                        }
                    }
                }

                item {}
            }

            Row(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppOutlinedFilledButton(
                    text = "New", modifier = Modifier.weight(1f)
                ) {
                    onAddNewClick()
                }

                AppFilledButton(
                    text = "OK", modifier = Modifier.weight(1f)
                ) {
                    if (selectedUser.value.isEmpty()) {
                        Toast.makeText(context, "Please select a contact first", Toast.LENGTH_SHORT).show()
                        return@AppFilledButton
                    }
                    onBackClick()
                }
            }
        }
    }
}

@Composable
fun ContactInfoCard(user: User, selected: Boolean, onClick: () -> Unit) {

    CustomElevatedCard(
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp,
                    horizontal =  dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = user.name,
                icon = painterResource(R.drawable.ic_name),
                rightView = {
                    AppCheckbox(selected, { onClick() })
                }
            )

            IconAndTextRow(
                text = "Tech Support One LLC",
                icon = painterResource(R.drawable.ic_company),
                showDivider = false
            )

            IconAndTextRow(
                text = "mountainview1@weatec.com",
                icon = painterResource(R.drawable.ic_email),
                showDivider = false
            )

            IconAndTextRow(
                text = "40 Sportsman Lane\nVelit qui velit sun\nAL, 54535",
                icon = painterResource(R.drawable.ic_location),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconWithText(
                    "(717)723-8903",
                    painterResource(R.drawable.ic_call)
                )
                VerticalDivider(
                    modifier = Modifier.padding(vertical = 5.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
                IconWithText(
                    "(717)723-8903",
                    painterResource(R.drawable.ic_call)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        AssignContactScreen(contactLabel = "Primary")
    }
}