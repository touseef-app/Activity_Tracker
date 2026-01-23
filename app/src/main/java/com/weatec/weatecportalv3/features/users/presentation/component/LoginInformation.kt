package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.R
import androidx.compose.ui.text.TextStyle
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppUnderlineButton
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.utils.ConfirmPasswordValidator
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.generateRandomPassword
import com.weatec.weatecportalv3.ui.theme.LocalColors

@Composable
fun LoginInformation(
    viewModel: LoginInformationViewModel,
    isAddingUser: Boolean,
    userId: Int? = null,
    userName: String? = null,
    onEmailNewPasswordClick: () -> Unit,
    onSubmit: () -> Unit
) {
    val showUserTypesListLoading = remember { mutableStateOf(false) }
    val userTypesListState by viewModel.userTypesListState.collectAsState()

    val passwordValidator = if(isAddingUser) NotEmptyValidator(stringResource(R.string.password)) else null
    val passwordLabel = if(isAddingUser) stringResource(R.string.password) + " *" else stringResource(R.string.password)
    val confirmPasswordValidator = if(isAddingUser) ConfirmPasswordValidator(
        false,
        viewModel.loginInfo.password
    ) else ConfirmPasswordValidator(true, viewModel.loginInfo.password)
    val confirmPasswordLabel = if(isAddingUser) stringResource(R.string.confirm_password) + " *" else stringResource(R.string.confirm_password)

    LaunchedEffect(Unit) {

        snapshotFlow { userTypesListState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showUserTypesListLoading.value = true
                    }
                    is DataState.Success -> {
                        showUserTypesListLoading.value = false
                    }
                    is DataState.Error -> {
                        showUserTypesListLoading.value = false
                    }
                    else -> {}
                }
            }
    }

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
                label = stringResource(R.string.user_name) + " *",
                validator = NotEmptyValidator(stringResource(R.string.user_name)),
                errorMsg = viewModel.usernameError.value,
                onFocusLost = {
                    if (viewModel.loginInfo.userName != "" && viewModel.loginInfo.userName != userName){
                        viewModel.checkUsernameAvailability(viewModel.loginInfo.userName, userId)
                    }
                },
                isFormSubmit = viewModel.validateForm.value,
                focusKey = stringResource(R.string.user_name),
                focusField = viewModel.focusField,
            )
            FormTextField(
                value = viewModel.loginInfo.password,
                onValueChange = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(password = it)
                },
                label = passwordLabel,
                validator = passwordValidator,
                isFormSubmit = viewModel.validateForm.value,
                isPassword = true,
                focusKey = stringResource(R.string.password),
                focusField = viewModel.focusField,
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween/* SpaceAround*///spacedBy(10.dp)
            ) {

                AppUnderlineButton(
                    text = stringResource(R.string.insert_random_password),
                ) {
                    val newPassword = generateRandomPassword(8)
                    viewModel.loginInfo = viewModel.loginInfo.copy(
                        password = newPassword,
                        confirmPassword = newPassword
                    )
                }
                if (PermissionsManager.canViewModule(Module.Users.EmailPasswordAccess)) {
                    AppUnderlineButton(
                        text = stringResource(R.string.email_new_password),
                    ) {
                        onEmailNewPasswordClick()
                    }
                }
            }

            FormTextField(
                value = viewModel.loginInfo.confirmPassword,
                onValueChange = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(confirmPassword = it)
                },
                label = confirmPasswordLabel,
                validator = confirmPasswordValidator,
                isFormSubmit = viewModel.validateForm.value,
                isPassword = true,
                focusKey = stringResource(R.string.confirm_password),
                focusField = viewModel.focusField,
            )

            FormDropdown(
                userTypesListState.userTypesList,
                selectedOption = viewModel.loginInfo.userType,
                onOptionSelected = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(userType = it)
                },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.user_type) + " *",
                isLoading = showUserTypesListLoading.value,
                validator = DropDownValidator(stringResource(R.string.user_type)),
                isFormSubmit = viewModel.validateForm.value,
                focusKey = stringResource(R.string.user_type),
                focusField = viewModel.focusField,
                showClearButton = true,
                onClearDropDown = {
                    viewModel.loginInfo = viewModel.loginInfo.copy(userType = null)
                },
                isEnabled = /*if (isAddingUser) true else */PermissionsManager.canViewModule(Module.Users.AssignRole)
            )

            if (!isAddingUser) {
                HeadingWithText(
                    modifier = Modifier.fillMaxWidth(),
                    headingTextStyle = TextStyle(
                        color = LocalColors.current.dialogColor,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp
                    ),
                    headingText = stringResource(R.string.logins_last_30_days),
                    text = viewModel.loginInfo.lastMonthLoginHistory,
                )
                /*
                FormTextField(
                    value = viewModel.loginInfo.lastMonthLoginHistory,
                    onValueChange = {
                        viewModel.loginInfo = viewModel.loginInfo.copy(lastMonthLoginHistory = it)
                    },
                    label = stringResource(R.string.logins_last_30_days),
                    validator = null,
                    isFormSubmit = viewModel.validateForm.value,
                    isEnabled = false
                )*/
            }

        }
    }
}