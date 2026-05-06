package com.weatec.weatecportalv3.features.contacts.presentation.contact_details_screen


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactLinkUser
import com.weatec.weatecportalv3.features.contacts.presentation.components.ContactForm
import com.weatec.weatecportalv3.features.contacts.presentation.components.ContactFormViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ContactDetailsScreen(
    viewModel: ContactDetailsViewModel = hiltViewModel(),
    contactFormViewModel: ContactFormViewModel = hiltViewModel(),
    onLinkedUserClick: (Int) -> Unit = {},
    onBackClick: () -> Unit = {},
    onContactDelete: (Contact) -> Unit = {},
    onContactUpdate: () -> Unit = {}
) {

    val context = LocalContext.current
    var showLoader by remember { mutableStateOf(false) }
    var showDeleteDialog = remember { mutableStateOf(false) }
    val detailsState by viewModel.detailsState.collectAsState()
    val formState by contactFormViewModel.formState.collectAsState()

    val titles = listOf("Details", "Linked Users")
    var tabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(formState) {
        if (formState.statesListState == DataState.Success && detailsState.contact == null) {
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
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onContactUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onContactDelete(detailsState.contact ?: Contact())
                }

                else -> {}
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
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.contact_details), onLeftClick = {
            onBackClick()
        }, rightView = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                if (PermissionsManager.canViewModule(Module.Contacts.Delete)) {
                    IconButton(
                        onClick = {
                            showDeleteDialog.value = true
                        },
                        modifier = Modifier.size(24.dp),
                        content = {
                            Image(
                                painterResource(R.drawable.ic_trash),
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                            )
                        }
                    )
//                    Image(
//                        painterResource(R.drawable.ic_trash),
//                        contentDescription = null,
//                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                        modifier = Modifier
//                            .clickable(onClick = {
//                                showDeleteDialog.value = true
//                            }),
//                    )
                }
            }
        })

        Column(
//            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            SecondaryTabRow(
                selectedTabIndex = tabIndex,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                titles.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = tabIndex == index,
                        onClick = { tabIndex = index })
                }
            }

            Box(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            ) {
                when (tabIndex) {

                    0 ->

                        LazyColumn(
                            modifier = Modifier.padding(WindowInsets.ime.asPaddingValues()),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                        ) {

                            item {}

                            item {
                                ContactForm(contactFormViewModel)
                            }

                            item {}

                            if (PermissionsManager.canViewModule(Module.Contacts.Update)) {
                                item {
                                    AppFilledButton(
                                        text = stringResource(id = R.string.save),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        contactFormViewModel.validateForm()?.let {
                                            viewModel.onSave(it)
                                        }
                                    }

                                }
                            }

                            item {}
                        }

                    1 -> {
                        if (detailsState.linkedUsersState == DataState.Loading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        } else if (detailsState.linkedUsers.isEmpty()) {
                            NoContentView("No Users Found", null)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                            ) {
                                item {}

                                items(detailsState.linkedUsers) { item ->
                                    UserInfoCard(user = item){
                                        onLinkedUserClick(item.userId ?: -1)
                                    }
                                }

                                item {}
                            }
                        }
                    }
                }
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

@Composable
private fun UserInfoCard(user: ContactLinkUser, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = user.name ?: "", icon = null, border = SideBorder.BOTTOM
            )

            IconAndTextRow(
                text = user.email ?: "",
                icon = painterResource(R.drawable.ic_email),
            )

            IconAndTextRow(
                text = "Secondary",
                icon = painterResource(R.drawable.ic_contact_type),
                border = SideBorder.BOTTOM
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f), contentAlignment = Alignment.Center
                ) {
                    IconAndTextRow(
                        modifier = Modifier,
                        text = user.phone ?: "N/A",
                        icon = painterResource(R.drawable.ic_call),
                    )
                }
                VerticalDivider(
                    modifier = Modifier.height(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
                Box(
                    modifier = Modifier.weight(1f), contentAlignment = Alignment.Center
                ) {
                    IconAndTextRow(
                        modifier = Modifier,
                        text = user.cell ?: "N/A",
                        icon = painterResource(R.drawable.ic_call),
                    )
                }
            }
        }
    }
}