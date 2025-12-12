package com.weatec.weatecportalv3.features.contacts.presentation.new_contact_screen


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.toContact
import com.weatec.weatecportalv3.features.contacts.presentation.components.ContactForm
import com.weatec.weatecportalv3.features.contacts.presentation.components.ContactFormViewModel
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun NewContactScreen(
    navController: NavHostController,
    contactCategory: ContactCategory? = null,
    isUpdating: Boolean = false,
    contact: Contact? = null,
    viewModel: NewContactScreenViewModel = hiltViewModel(),
    contactFormViewModel: ContactFormViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContactAdd: () -> Unit = {}
) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (contact != null){
            contactFormViewModel.populate(contact)
            contactFormViewModel.isUpdating.value = true
            contactFormViewModel.updatingContactState.value = contact.state ?: ""
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    if (isUpdating && contact != null){
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("updated_contact_result", Pair(
                                contactCategory,
                                contactFormViewModel.
                                contactInfo.toContact()
                                    .copy(
                                        smsAlertYN = contact.smsAlertYN,
                                        enableSmsNr = contact.enableSmsNr )
                            ))
                    } else if(!isUpdating){
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("newly_added_contact_result", Pair(
                                contactCategory,
                                viewModel.newlyAddedContact
                            ))
                    }
                    onContactAdd()
                }

                else -> {}

            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.enter_new_contact), onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            LazyColumn(
                modifier = Modifier.weight(1f).padding(WindowInsets.ime.asPaddingValues()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                item {
                    ContactForm(
                        contactFormViewModel
                    )
                }

                item {
                    AppFilledButton(
                        text = stringResource(id = R.string.save),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isUpdating && contact != null) {
                            contactFormViewModel.validateForm()?.let {
                                viewModel.onUpdateContact(it, contact.smsAlertYN ?: "")
                            }
                        } else {
                            contactFormViewModel.validateForm()?.let {
                                viewModel.onSave(it)
                            }
                        }
                    }
                }

//                item {}
            }
        }
    }
    if (viewModel.showLoader.value) {
        ProgressDialog()
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        NewContactScreen(navController = NavHostController(LocalContext.current))
    }
}