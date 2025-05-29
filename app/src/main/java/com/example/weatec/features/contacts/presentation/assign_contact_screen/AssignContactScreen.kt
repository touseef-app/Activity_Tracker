package com.example.weatec.features.contacts.presentation.assign_contact_screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.features.contacts.presentation.components.ContactInfoCard
import com.example.weatec.features.contacts.presentation.contacts_list_screen.ContactsListViewModel
import com.example.weatec.features.users.domain.ContactCategory
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun AssignContactScreen(
    navController: NavHostController,
    viewModel: ContactsListViewModel = hiltViewModel(),
    contactLabel: ContactCategory,
    onBackClick: () -> Unit = {},
    onAddNewClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val selectedUser = remember { mutableStateOf<Contact?>(null) }
    val listState = rememberLazyListState()

    val searchQuery = remember { mutableStateOf("") }
    val performSearch = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        performSearch.value = true
    }

    LaunchedEffect(performSearch.value) {
        if (performSearch.value) {
            viewModel.updateFilters(
                ContactsListFilters(
                    userName = searchQuery.value
                )
            )
        }
        performSearch.value = false
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.contacts.value.lastIndex) {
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
                "Select a ${contactLabel.displayName} contact or Click New",
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                ),
            )

            SearchTextField(
                value = searchQuery.value,
                onValueChange = { searchQuery.value = it },
                placeholder = stringResource(id = R.string.search_device),
                color = LocalColors.current.textFieldHint,
                onActionClicked = {
                    performSearch.value = true
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item {}

//                val users = viewModel.contacts.value
                items(viewModel.contacts.value) { item ->
                    ContactInfoCard(item, rightView = {
                        AppCheckbox(selectedUser.value == item, {
                            if (selectedUser.value != item) {
                                selectedUser.value = item
                            } else {
                                selectedUser.value = null
                            }
                        })
                    }) {
                        if (selectedUser.value != item) {
                            selectedUser.value = item
                        } else {
                            selectedUser.value = null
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
                modifier = Modifier,//.padding(bottom = dimensionResource(R.dimen.padding_between_content)),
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
                    if (selectedUser.value ==  null) {
                        Toast.makeText(context, "Please select a contact first", Toast.LENGTH_SHORT)
                            .show()
                        return@AppFilledButton
                    }
//                    onBackClick()

                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("selected_contact_result", Pair(contactLabel, selectedUser.value))
                    navController.popBackStack()

                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        AssignContactScreen(navController = NavHostController(context = LocalContext.current), contactLabel = ContactCategory.PRIMARY)
    }
}