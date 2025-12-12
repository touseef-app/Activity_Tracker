package com.weatec.weatecportalv3.features.contacts.presentation.assign_contact_screen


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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.SearchTextField
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.PhoneNumberVisualTransformation
import com.weatec.weatecportalv3.core.utils.PhoneValidator
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactsListFilters
import com.weatec.weatecportalv3.features.contacts.presentation.components.ContactInfoCard
import com.weatec.weatecportalv3.features.contacts.presentation.contacts_list_screen.ContactsListViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AssignContactScreen(
    navController: NavHostController,
    viewModel: ContactsListViewModel = hiltViewModel(),
    title: String = stringResource(id = R.string.add_contact),
    showWMRCFilters: Boolean = false,
    fromAddUserScreen: Boolean = false,
    contactLabel: ContactCategory,
    onBackClick: () -> Unit = {},
    onAddNewClick: () -> Unit = {},
    onAddFromUserInfoClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val selectedUser = remember { mutableStateOf<Contact?>(null) }
    val listState = rememberLazyListState()
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    val name = remember { mutableStateOf<String?>(null) }
    val company = remember { mutableStateOf<String?>(null) }
    val email = remember { mutableStateOf<String?>(null) }
    val phone = remember { mutableStateOf<String?>(null) }
    val performSearch = remember { mutableStateOf(false) }

//    LaunchedEffect(Unit) {
//        performSearch.value = true
//    }

    // receive result from NewContactScreen
    LaunchedEffect(savedStateHandle?.get<Pair<ContactCategory, Contact>?>("newly_added_contact_result")) {
        val result = savedStateHandle?.remove<Pair<ContactCategory, Contact>>("newly_added_contact_result")
        result?.let { (label, contact) ->
            // send result back to the previous screen
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("selected_contact_result", Pair(contactLabel, contact))

            navController.popBackStack()
        }
    }

    LaunchedEffect(performSearch.value) {
        if (performSearch.value) {
            viewModel.updateFilters(
                ContactsListFilters(
                    userName = name.value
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
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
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

    if (viewModel.showLoader.value && viewModel.contacts.value.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(title, onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_screens)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            if (showWMRCFilters) {
                var validateForm = remember { mutableStateOf(false) }
                val focusManager = LocalFocusManager.current
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        FormTextField(
                            value = name.value ?: "",
                            onValueChange = { name.value = if (it.isEmpty()) null else it },
                            label = stringResource(R.string.full_name),
                            modifier = Modifier.weight(1f),
                            isFormSubmit = validateForm.value
                        )
                        FormTextField(
                            value = company.value ?: "",
                            onValueChange = { company.value = if (it.isEmpty()) null else it },
                            label = stringResource(R.string.company_name),
                            modifier = Modifier.weight(1f),
                            isFormSubmit = validateForm.value
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        FormTextField(
                            value = email.value ?: "",
                            onValueChange = { email.value = if (it.isEmpty()) null else it },
                            label = stringResource(R.string.email),
                            modifier = Modifier.weight(1f),
                            validator = EmailValidator(isNullable = true),
                            isFormSubmit = validateForm.value
                        )
                        FormTextField(
                            value = phone.value ?: "",
                            onValueChange = { phone.value = if (it.isEmpty()) null else it },
                            label = stringResource(R.string.phone),
                            modifier = Modifier.weight(1f),
                            validator = PhoneValidator(isNullable = true),
                            keyboardType = KeyboardType.Phone,
                            visualTransformation = PhoneNumberVisualTransformation(),
                            isFormSubmit = validateForm.value,
                        )
                    }

                    AppFilledButton(
                        text = stringResource(R.string.search),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        validateForm.value = true
                        if (email.value != null && !EmailValidator(isNullable = true).validate(email.value!!).isValid) {
                            return@AppFilledButton
                        }
                        focusManager.clearFocus()
                        validateForm.value = false
                        viewModel.updateFilters(
                            ContactsListFilters(
                                userName = name.value,
                                companyName = company.value,
                                email = email.value,
                                phone = phone.value
                            )
                        )
                    }
                }
            } else {
                Text(
                    "Select a ${contactLabel.displayName} contact or Click New",
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                    ),
                )

                SearchTextField(
                    value = name.value ?: "",
                    onValueChange = { name.value = if (it.isEmpty()) null else it },
                    placeholder = stringResource(id = R.string.search_user),
                    color = LocalColors.current.textFieldHint,
                    onActionClicked = {
                        performSearch.value = true
                    }
                )
            }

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
                if (viewModel.showLoader.value && viewModel.contacts.value.isNotEmpty()) {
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
                    if (selectedUser.value == null) {
                        AppToast.makeText(context, "Please select a contact first", Toast.LENGTH_SHORT)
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
            if (fromAddUserScreen){
                AppOutlinedFilledButton(
                    text = "New From User Info", modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.button_large_height))
                ) {
                    onAddFromUserInfoClick()
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        AssignContactScreen(
            navController = NavHostController(context = LocalContext.current),
            contactLabel = ContactCategory.PRIMARY
        )
    }
}