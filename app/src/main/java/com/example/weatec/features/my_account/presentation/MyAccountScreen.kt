package com.example.weatec.features.my_account.presentation

import android.R.attr.label
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.ConfirmPasswordValidator
import com.example.weatec.core.utils.DropDownValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.users.presentation.component.PersonalInformation
import com.example.weatec.features.users.presentation.edit_user_screen.TabInfo
import com.example.weatec.features.users.presentation.edit_user_screen.TabView
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MyAccountScreen(
    viewModel: MyAccountViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val selectedTab by viewModel.selectedTab.collectAsState()
    val context = LocalContext.current
    val statesListState by viewModel.personalInfoViewModel.statesListState.collectAsState()

    val billTypesListState by viewModel.billTypesListState.collectAsState()

    LaunchedEffect(statesListState) {
        if (statesListState.dataState == DataState.Success) {
            viewModel.getBillTypes()
        }
    }

    LaunchedEffect(billTypesListState) {
        if (billTypesListState.dataState == DataState.Success) {
            viewModel.getDetails(AppState.currentUser.value?.userId ?: -1)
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
                }

                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.my_account
            ),
            leftIcon = painterResource(R.drawable.hamburger),
            onLeftClick = {
                drawerController.open()
            },
        )
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TabView(
                listOf(
                    TabInfo.AccountInfo,
                    TabInfo.MyAccounts,
                    TabInfo.MyDevices,
                ) + listOfNotNull(if (PermissionsManager.canViewModule(Module.Users.ViewCdl)) TabInfo.DirectoryLogins else null),
                selectedIndex = selectedTab,
                onTabSelected = { viewModel.updateSelectedTab(it) }
            )
            Box {
                when (selectedTab) {
                    TabInfo.AccountInfo -> LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                    )
                    {
                        item {}

                        item {
                            PersonalInformation(
                                viewModel.personalInfoViewModel,
                                false,
                                {}
                            )
                        }

                        item {
                            BillingInfoView(viewModel)
                        }

                        item {
                            LoginInfoView(viewModel)
                        }

                        if (PermissionsManager.canViewModule(Module.MyAccount.Update)) {
                            item {
                                AppFilledButton(
                                    text = stringResource(id = R.string.save),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    viewModel.validateForm.value = true
                                    viewModel.save()
                                }
                            }
                        }

                        item {}
                    }


                    else -> NoContentView("", painterResource(R.drawable.tab_incident))
                }
            }
        }
    }

    if ( viewModel.showLoader.value) {
        ProgressDialog()
    }
}

@Composable
private fun BillingInfoView(viewModel: MyAccountViewModel) {
    val billTypesListState by viewModel.billTypesListState.collectAsState()

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.billing_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            FormTextField(
                value = viewModel.billingInfo.numberOfDevices?.toString() ?: "",
                onValueChange = {
                    viewModel.billingInfo =
                        viewModel.billingInfo.copy(numberOfDevices = it)
                },
                label = stringResource(R.string.no_of_billable_device) + " *",
                validator = null,
                isFormSubmit = viewModel.validateForm.value,
            )

            FormDropdown(
                billTypesListState.billTypesList,
                selectedOption = viewModel.billingInfo.billType,
                onOptionSelected = {
                    viewModel.billingInfo = viewModel.billingInfo.copy(billType = it)
                },
                getLabel = { it.label },
                label = stringResource(R.string.state),
                isLoading = billTypesListState.dataState == DataState.Loading,
                validator = DropDownValidator(stringResource(R.string.state)),
                isFormSubmit = viewModel.validateForm.value
            )
        }
    }
}

@Composable
private fun LoginInfoView(viewModel: MyAccountViewModel) {

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.login_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            FormTextField(
                value = viewModel.loginInfo.userName,
                onValueChange = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(userName = it)
                },
                label = "Log-in " + stringResource(R.string.user_name) + " *",
                validator = NotEmptyValidator(stringResource(R.string.user_name)),
                isFormSubmit = viewModel.validateForm.value,
            )

            FormTextField(
                value = viewModel.loginInfo.password,
                onValueChange = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(password = it)
                },
                label = stringResource(R.string.change_password) + "*",
                validator = null,
                isFormSubmit = viewModel.validateForm.value,
                isPassword = true,
            )

            FormTextField(
                value = viewModel.loginInfo.confirmPassword,
                onValueChange = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(confirmPassword = it)
                },
                label = stringResource(R.string.verify_password) + "*",
                validator = ConfirmPasswordValidator(
                    viewModel.loginInfo.password.isEmpty(),
                    viewModel.loginInfo.password
                ),
                isFormSubmit = viewModel.validateForm.value,
                isPassword = true,
            )
        }
    }
}