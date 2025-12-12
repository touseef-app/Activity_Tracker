package com.weatec.weatecportalv3.features.my_account.presentation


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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.ConfirmPasswordValidator
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.devices.presentation.user_devices.UserDevicesList
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.users.presentation.component.ChurchDirectoryLogins
import com.weatec.weatecportalv3.features.users.presentation.component.PersonalInformation
import com.weatec.weatecportalv3.features.users.presentation.edit_user_screen.TabInfo
import com.weatec.weatecportalv3.features.users.presentation.edit_user_screen.TabView
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MyAccountScreen(
    viewModel: MyAccountViewModel = hiltViewModel(),
) {

    val scrollState = rememberScrollState()
    val drawerController = LocalDrawerController.current
    val selectedTab by viewModel.selectedTab.collectAsState()
    val context = LocalContext.current
    val statesListState by viewModel.personalInfoViewModel.statesListState.collectAsState()

    val myDataState by viewModel.myDataState.collectAsState()

    LaunchedEffect(statesListState) {
        if (statesListState.dataState == DataState.Success) {
            viewModel.getBillTypes()
        }
    }

    LaunchedEffect(myDataState) {
        if (myDataState.dataState == DataState.Success) {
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
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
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
                    TabInfo.MyContacts,
                    TabInfo.MyDevices,
                ) + listOfNotNull(if (PermissionsManager.canViewModule(Module.Users.ViewCdl)) TabInfo.DirectoryLogins else null),
                selectedIndex = selectedTab,
                onTabSelected = { viewModel.updateSelectedTab(it) }
            )
            Box {
                when (selectedTab) {
                    TabInfo.AccountInfo -> Column(
                        modifier = Modifier
                            .verticalScroll(scrollState)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                    )
                    {
                        Spacer(modifier = Modifier)
                        PersonalInformation(
                            viewModel.personalInfoViewModel,
                            false,
                            {}
                        )

                        BillingInfoView(viewModel)

                        LoginInfoView(viewModel)

                        if (PermissionsManager.canViewModule(Module.MyAccount.Update)) {
                            AppFilledButton(
                                text = stringResource(id = R.string.save),
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                viewModel.validateForm.value = true
                                viewModel.save(context)
                            }
                        }
                        Spacer(modifier = Modifier)
                    }

                    TabInfo.MyContacts ->
                        when (myDataState.contactsState) {
                            DataState.Idle -> LaunchedEffect(Unit) {
                                viewModel.getMyContacts(
                                    AppState.currentUser.value?.userId ?: -1
                                )
                            }

                            DataState.Loading -> Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Loader()
                                }
                            }

                            DataState.Success -> LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                            ) {
                                item {}

                                items(myDataState.contactsList) { item ->
                                    UserInfoCard(user = item)
                                }

                                item {}
                            }

                            else -> NoContentView(
                                "No Contacts found",
                                painterResource(R.drawable.ic_congregation)
                            )
                        }

                    TabInfo.MyDevices -> UserDevicesList(
                        userId = AppState.currentUser.value?.userId ?: -1,
                        onAddClick = null,
                        onEditDeviceClick = null,
                    )

                    TabInfo.DirectoryLogins -> if (viewModel.churchDirectoryLoginsViewModel != null) ChurchDirectoryLogins(
                        viewModel.churchDirectoryLoginsViewModel!!,
                        showDelete = false
                    ) else null

                    else -> NoContentView("", painterResource(R.drawable.tab_incident))
                }
            }
        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }
}

@Composable
private fun BillingInfoView(viewModel: MyAccountViewModel) {
    val myDataState by viewModel.myDataState.collectAsState()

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
                myDataState.billTypesList,
                selectedOption = viewModel.billingInfo.billType,
                onOptionSelected = {
                    viewModel.billingInfo = viewModel.billingInfo.copy(billType = it)
                },
                getLabel = { it.label },
                label = stringResource(R.string.device_bill_type) + " *",
                isLoading = myDataState.dataState == DataState.Loading,
                validator = DropDownValidator(stringResource(R.string.device_bill_type)),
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
                focusKey = stringResource(R.string.user_name),
                focusField = viewModel.focusField,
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
                focusKey = stringResource(R.string.change_password),
                focusField = viewModel.focusField,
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
                focusKey = stringResource(R.string.verify_password),
                focusField = viewModel.focusField,
            )
        }
    }
}

@Composable
private fun UserInfoCard(user: Contact /*onClick: () -> Unit*/) {
    CustomElevatedCard(
//        onClick = onClick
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


            if (user.phone != null || user.cell != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    user.phone?.let {
                        Box(
                            modifier = Modifier.weight(1f), contentAlignment = Alignment.Center
                        ) {
                            IconAndTextRow(
                                modifier = Modifier,
                                text = it,
                                icon = painterResource(R.drawable.ic_call),
                            )
                        }
                    }
                    if (user.phone != null && user.cell != null) {
                        VerticalDivider(
                            modifier = Modifier.height(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    user.cell?.let {
                        Box(
                            modifier = Modifier.weight(1f), contentAlignment = Alignment.Center
                        ) {
                            IconAndTextRow(
                                modifier = Modifier,
                                text = it,
                                icon = painterResource(R.drawable.ic_call),
                            )
                        }
                    }
                }
            }
        }
    }
}