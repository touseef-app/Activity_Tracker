package com.example.weatec.features.users.presentation.add_user_screen

import android.util.Log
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppUnderlineButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.features.users.presentation.component.LoginInformation
import com.example.weatec.features.users.presentation.component.OtherInformation
import com.example.weatec.features.users.presentation.component.PersonalInformation
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.ProgressDialog
import kotlinx.coroutines.launch

@Composable
fun AddUserScreen(
    navController: NavHostController,
    viewModel: AddUserViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAssignContactClick: (ContactCategory) -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val primaryContactError = remember { mutableStateOf(false) }

    val selectedContacts by viewModel.selectedContacts.collectAsState()
//    val primaryContactError by viewModel.primaryContactError.collectAsState()

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle


    LaunchedEffect(Unit) {
        viewModel.primaryContactError.collectLatest {
            primaryContactError.value = it
            if (it){
                bringIntoViewRequester.bringIntoView()
            }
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
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onBackClick()
                }

                else -> {}

            }
        }
    }


    LaunchedEffect(savedStateHandle?.get<Pair<ContactCategory, Contact>?>("selected_contact_result")) {
        val result = savedStateHandle?.remove<Pair<ContactCategory, Contact>>("selected_contact_result")
        result?.let { (label, contactName) ->
            viewModel.setContactForCategory(label, contactName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.user_settings), onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier
                .fillMaxWidth().verticalScroll(scrollState)
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

//                PersonalInformation(viewModel.personalInfoViewModel)

            PersonalInformation(
                viewModel.personalInfoViewModel,
                true,
                onSubmit = { /*viewModel.submit()*/ },
            )

            LoginInformation(
                viewModel.loginInfoViewModel,
                true,
                onEmailNewPasswordClick = {},
                onSubmit = {},
            )

            OtherInformation(
                viewModel.otherInfoViewModel,
                isAddingUser = true,
                onSubmit = {},
            )

            ContactsList(bringIntoViewRequester = bringIntoViewRequester, primaryContactError.value, onAssignContactClick, selectedContacts)

            AppFilledButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.save)
            ) {
                viewModel.addUser(context)
            }

        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
//        Box(
//            modifier = Modifier.fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            Loader()
//        }
    }
}

@Composable
private fun ContactsList(bringIntoViewRequester: BringIntoViewRequester, primaryContactError: Boolean, onAssignContactClick: (ContactCategory) -> Unit, contacts: Map<ContactCategory, Contact>) {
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
                color = MaterialTheme.colorScheme.onSurface
            ), modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester)
        )

        if (primaryContactError) {
            Text(
                text = "Primary contact is required",
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.error
            )
        }

        ContactCategory.entries.forEach { category ->
            ContactsListRow(category, onAssignContactClick, contact = contacts[category])
        }

    }
}

@Composable
private fun ContactsListRow(category: ContactCategory, onAssignContactClick: (ContactCategory) -> Unit, contact: Contact?) {
    CustomElevatedCard{
        Row(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_cards_content))
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    category.displayName,
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = LocalColors.current.textFieldHint
                    )
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
                Row {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = contact?.name ?: "",
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = LocalColors.current.textFieldHint
                        )
                    )
                    Text(
                        contact?.phone ?: "",
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = LocalColors.current.textFieldHint
                        )
                    )
                }
            }

            AppUnderlineButton(
                text = stringResource(R.string.update),
                style = TextStyle(
                    color = LocalColors.current.textFieldHint,
                    fontSize = 12.sp
                )
            ) {
                onAssignContactClick(category)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        AddUserScreen(navController = NavHostController(LocalContext.current))
    }
}