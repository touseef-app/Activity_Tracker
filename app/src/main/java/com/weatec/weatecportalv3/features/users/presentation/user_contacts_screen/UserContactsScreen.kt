package com.weatec.weatecportalv3.features.users.presentation.user_contacts_screen


import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.ColorType
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UserContactsScreen(
    onAssignContactClick: (ContactCategory) -> Unit,
    onEditContactClick: (ContactCategory, Contact) -> Unit,
    viewModel: UserContactsViewModel,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
//    val userContactsState by viewModel.userContactsState.collectAsState()
    val selectedContacts by viewModel.selectedContacts.collectAsState()
    var showRemoveContactDialog by remember { mutableStateOf(false) }
    var categoryToRemove by remember { mutableStateOf<ContactCategory?>(null) }
    var contactIdToRemove by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            item{
                ContactCategory.entries.forEach { category ->
                    ContactInfoCard(
                        category = category,
                        contact = selectedContacts[category] ?: Contact(),
                        onAssignContactClick = onAssignContactClick,
                        onEditContactClick = onEditContactClick,
                        onRemoveContactClick = { category, contactId ->
                            categoryToRemove = category
                            contactIdToRemove = contactId
                            showRemoveContactDialog = true
                        },
                        onSmsCheckChange = { contactCategory, contact ->
                            viewModel.updateContact(category = contactCategory, contact = contact)
                        },
                        onClick = {})
                    Spacer(Modifier.height(10.dp))
                }
            }

            item {}
        }
        if (viewModel.showLoader.value) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Loader()
            }
        }
    }
    // Dialog
    if (showRemoveContactDialog) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Remove",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showRemoveContactDialog = false
                categoryToRemove?.let { category ->
                    contactIdToRemove?.let { contactId ->
                        viewModel.removeUserContact(category, contactId)
                    }
                }

            },
            onCancel = {
                showRemoveContactDialog = false
                categoryToRemove = null
                contactIdToRemove = null
            }
        )
    }
}

@Composable
private fun ContactInfoCard(
    category: ContactCategory,
    contact: Contact,
    onClick: () -> Unit,
    onAssignContactClick: (ContactCategory) -> Unit,
    onEditContactClick: (ContactCategory, Contact) -> Unit,
    onSmsCheckChange: (ContactCategory, Contact) -> Unit,
    onRemoveContactClick: (ContactCategory, Int) -> Unit,
) {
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
                text = category.displayName,
                icon = painterResource(R.drawable.ic_contact_type),
                border = SideBorder.BOTTOM
            )

            contact.name?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_name),
                )
            }
            contact.email?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_email),
                )
            }
            /*IconAndTextRow(
                text = category.displayName,
                icon = painterResource(R.drawable.ic_contact_type),
            )*/
            contact.phone?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_phone),
                )
            }
            contact.cell?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_call),
                    border = SideBorder.BOTTOM
                )
            }
            if (PermissionsManager.canViewModule(Module.Users.Update)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    if (category == ContactCategory.PRIMARY && PermissionsManager.canViewModule(Module.Contacts.Update)) {
                        AppCheckbox(
                            checked = (contact.smsAlertYN == "Y"),
                            enabled = (contact.contactId != 0),
                            onCheckedChange = {
                                onSmsCheckChange(category, contact)
                            },
                            label = "SMS",
                            labelStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                            )
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (contact.contactId != 0) {
                        AppOutlinedFilledButton(
                            modifier = Modifier.height(25.dp),
//                    enabled = contact.contactId != 0,
                            text = "Edit",
                            contentPadding = PaddingValues(0.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = LocalColors.current.tabItemSelected,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            textStyle = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            onEditContactClick(category, contact)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (category != ContactCategory.PRIMARY && contact.contactId != 0) {
                        AppOutlinedFilledButton(
                            modifier = Modifier.height(25.dp),
//                        enabled = contact.contactId != 0,
                            text = "Remove",
                            contentPadding = PaddingValues(0.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = ColorType.Orange.fill,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ColorType.Orange.fill
                            ),
                            /*colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ColorType.Orange.fill,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),*/
                            textStyle = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp,
                                color = ColorType.Orange.text
                            )
                        ) {
                            onRemoveContactClick(category, contact.contactId)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }


                    AppOutlinedFilledButton(
                        modifier = Modifier.height(25.dp),
                        textModifier = Modifier.padding(horizontal = 5.dp),
                        text = "Select New",
                        contentPadding = PaddingValues(0.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = ColorType.Orange.fill,
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ColorType.Orange.fill
                        ),
                        textStyle = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 12.sp,
                            color = ColorType.Orange.text
                        )
                    ) {
                        onAssignContactClick(category)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        UserContactsScreen(
            {},
            onEditContactClick = { contactCategory, contact -> },
            hiltViewModel()
        )
    }
}