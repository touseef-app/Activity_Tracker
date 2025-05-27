package com.example.weatec.features.contacts.presentation.contact_details_screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.presentation.components.ContactForm
import com.example.weatec.features.contacts.presentation.components.ContactFormViewModel
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.device_details_screen.RecordDeleted
import com.example.weatec.features.devices.presentation.device_details_screen.SuccessWithMessage
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ContactDetailsScreen(
    viewModel: ContactDetailsViewModel = hiltViewModel(),
    contactFormViewModel: ContactFormViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContactDelete: (Contact) -> Unit = {},
    onContactUpdate: () -> Unit = {}
) {

    val context = LocalContext.current
    var showLoader by remember { mutableStateOf(true) }
    var showDeleteDialog = remember { mutableStateOf(false) }
    val detailsState by viewModel.detailsState.collectAsState()
    val formState by contactFormViewModel.formState.collectAsState()

    LaunchedEffect(formState) {
        if (formState.statesListState == DataState.Success) {
            viewModel.getDetails()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> showLoader = true

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is SuccessWithMessage -> {
                    showLoader = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onContactUpdate()
                }

                is RecordDeleted -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onContactDelete(detailsState.contact ?: Contact())
                }
            }
        }
    }


    LaunchedEffect(detailsState) {
        detailsState.contact?.let {
            contactFormViewModel.populate(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.contact_details), onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {

                item {}
                item {
                    ContactForm(contactFormViewModel)
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {

                        AppOutlinedFilledButton(
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.delete),
                            textStyle = MaterialTheme.typography.headlineLarge.merge(
                                color = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.error,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                                containerColor = Color.Transparent,
                            )
                        ) { showDeleteDialog.value = true }

                        AppFilledButton(
                            text = stringResource(id = R.string.save),
                            modifier = Modifier.weight(1f)
                        ) {
                            contactFormViewModel.validateForm()?.let {
                                viewModel.onSave(it)
                            }
                        }
                    }
                }

                item {}
            }
        }

        if (showLoader) {
            ProgressDialog()
        }

        if (showDeleteDialog.value) {
            CustomAlertDialog(
                title = "Are you sure?",
                message = "You won't be able to revert this!",
                actionTitle = "Delete",
                cancelTitle = "Cancel",
                actionColor = MaterialTheme.colorScheme.error,
                onAction = {
                    showDeleteDialog.value = false
                    viewModel.deleteContact()
                },
                onCancel = {
                    showDeleteDialog.value = false
                })
        }
    }
}