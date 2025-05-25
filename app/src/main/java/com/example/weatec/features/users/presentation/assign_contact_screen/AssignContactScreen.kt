package com.example.weatec.features.users.presentation.assign_contact_screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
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
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.features.users.data.api.Contact
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun AssignContactScreen(
    viewModel: AssignContactScreenViewModel = hiltViewModel(),
    contactLabel: String,
    onBackClick: () -> Unit = {},
    onAddNewClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val selectedUser = remember { mutableStateOf("") }
    val listState = rememberLazyListState()
//    val showContactsListLoading = remember { mutableStateOf(false) }

    val assignContactState by viewModel.assignContactState.collectAsState()

    LaunchedEffect(Unit) {

        snapshotFlow { assignContactState.contactsListState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                    }
                }
            }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == assignContactState.contactsList.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.currentPage == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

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
                state = listState,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item {}

//                val users = viewModel.users.value
                items(assignContactState.contactsList) { item ->
                    ContactInfoCard(item, selectedUser.value == item.name) {
                        if (selectedUser.value != item.name) {
                            selectedUser.value = item.name ?: ""
                        } else {
                            selectedUser.value = ""
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.padding(5.dp))
                }
                if (viewModel.showLoader.value && viewModel.currentPage > 1) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                            contentAlignment = Alignment.Center
                        ) {
                            Loader()
                        }
                    }
                }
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
fun ContactInfoCard(contact: Contact, selected: Boolean, onClick: () -> Unit) {

    CustomElevatedCard(
        onClick = onClick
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
                text = contact.name ?: "",
                icon = painterResource(R.drawable.ic_name),
                rightView = {
                    AppCheckbox(selected, { onClick() })
                },
                border = SideBorder.BOTTOM
            )

            IconAndTextRow(
                text = contact.company ?: "",
                icon = painterResource(R.drawable.ic_company),
            )

            IconAndTextRow(
                text = contact.email ?: "",
                icon = painterResource(R.drawable.ic_email),
            )

            IconAndTextRow(
                text = contact.address ?: "",
                icon = painterResource(R.drawable.ic_location),
                border = SideBorder.BOTTOM
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier,
                    text = contact.phone ?: "",
                    icon = painterResource(R.drawable.ic_call)
                )
                VerticalDivider(
                    modifier = Modifier.height(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = contact.cell ?: "",
                    icon = painterResource(R.drawable.ic_call)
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