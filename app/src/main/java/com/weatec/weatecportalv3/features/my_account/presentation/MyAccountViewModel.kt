package com.weatec.weatecportalv3.features.my_account.presentation

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.utils.ConfirmPasswordValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.formatPhoneNumber
import com.weatec.weatecportalv3.core.utils.unformatPhoneNumber
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.core.utils.PasswordValidator
import com.weatec.weatecportalv3.features.my_account.data.api.UpdateMyDetailsRequest
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetBillTypesUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetMyContactsUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetUserDetailsUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.UpdateUserDetailsUseCase
import com.weatec.weatecportalv3.features.users.domain.UserLoginInfo
import com.weatec.weatecportalv3.features.users.domain.UserPersonalInfo
import com.weatec.weatecportalv3.features.users.domain.ValidationResult
import com.weatec.weatecportalv3.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import com.weatec.weatecportalv3.features.users.presentation.component.ChurchDirectoryLoginsViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.PersonalInformationViewModel
import com.weatec.weatecportalv3.features.users.presentation.edit_user_screen.TabInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class MyAccountViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAllStatesUseCase: GetAllStatesUseCase,
    private val getUserDetailsUseCase: GetUserDetailsUseCase,
    private val getBillTypesUseCase: GetBillTypesUseCase,
    private val updateUserDetailsUseCase: UpdateUserDetailsUseCase,
    private val getMyContactsUseCase: GetMyContactsUseCase,
    private val getChurchDirectoryLoginsUseCase: GetChurchDirectoryLoginsUseCase,
    private val deleteChurchDirectoryLoginUseCase: DeleteChurchDirectoryLoginUseCase,

    ) : ViewModel() {

    val showLoader = mutableStateOf(true)

    private val _focusField = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val focusField: SharedFlow<String> = _focusField

    fun requestFocus(key: String) {
        _focusField.tryEmit(key)
    }

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _selectedTab = MutableStateFlow<TabInfo>(TabInfo.AccountInfo)
    val selectedTab: StateFlow<TabInfo> = _selectedTab.asStateFlow()

    private var _myDataState = MutableStateFlow(MyDataState())
    val myDataState = _myDataState.asStateFlow()

    var churchDirectoryLoginsViewModel: ChurchDirectoryLoginsViewModel? = null
    val personalInfoViewModel = PersonalInformationViewModel(false, getAllStatesUseCase)
    var loginInfo by mutableStateOf(UserLoginInfo())
    var billingInfo by mutableStateOf(BillingInfo())
    val validateForm = mutableStateOf(false)

    private var user: User = User()

    fun updateSelectedTab(tab: TabInfo) {
        _selectedTab.value = tab
    }

    fun getBillTypes() {
        viewModelScope.launch {
            setBillTypesListState(DataState.Loading, emptyList())
            getBillTypesUseCase.invoke()
                .onSuccess {
                    setBillTypesListState(DataState.Success, it)
                }
                .onFailure {
                    setBillTypesListState(DataState.Error(it.message ?: ""), emptyList())
                }
        }
    }

    fun setBillTypesListState(state: DataState, data: List<DropdownItem>) {
        _myDataState.update {
            it.copy(dataState = state, billTypesList = data)
        }
    }

    fun getDetails(id: Int) {
        if (user.userId != null) {
            return
        }
        churchDirectoryLoginsViewModel = ChurchDirectoryLoginsViewModel(
            getChurchDirectoryLoginsUseCase,
            deleteChurchDirectoryLoginUseCase,
            userId = id
        )
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserDetailsUseCase.invoke(id).onSuccess {
                user = it
                personalInfoViewModel.userInfo = personalInfoViewModel.userInfo.copy(
                    fullName = user.name ?: "",
                    companyName = user.companyName ?: "",
                    email = user.email ?: "",
                    address = user.address ?: "",
                    city = user.city ?: "",
                    zipCode = user.zipCode ?: "",
                    primaryPhone = unformatPhoneNumber(user.phone ?: ""),
                    secondaryPhone = unformatPhoneNumber(user.cell ?: ""),
                    state = personalInfoViewModel.statesListState.value.statesList.find { it.abbreviation == user.state },
                    userId = user.userId,
                    createdDate = user.createdAt
                )
                loginInfo = loginInfo.copy(
                    userName = user.userName ?: ""
                )
                billingInfo = billingInfo.copy(
                    numberOfDevices = user.manualDeviceCount?.toString() ?: "",
                    billType = if (user.deviceBillType != null) DropdownItem(
                        label = user.deviceBillType!!,
                        value = user.deviceBillType!!
                    ) else null
                )
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun getMyContacts(id: Int) {
        if (_myDataState.value.contactsState == DataState.Idle) {
            viewModelScope.launch {
                setMyContactsState(DataState.Loading, emptyList())
                getMyContactsUseCase.invoke(id).onSuccess {
                    setMyContactsState(DataState.Success, it)
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
            }
        }
    }

    fun setMyContactsState(state: DataState, data: List<Contact>) {
        _myDataState.update {
            it.copy(contactsState = state, contactsList = data)
        }
    }

    fun validateForm(context: Context): Boolean {
        personalInfoViewModel.validateForm.value = true

        // userInfo validation
        val personalInfoValidation : ValidationResult<UserPersonalInfo> = personalInfoViewModel.userInfo.validateAndFindInvalidField(context)
        personalInfoValidation.focusFieldKey?.let {
            personalInfoViewModel.requestFocus(it)
            return false
        }

        // username and password/confirmPassword validation
        when{
            !NotEmptyValidator("").validate(loginInfo.userName).isValid -> {
                requestFocus(context.getString(R.string.user_name))
                return false
            }

            !PasswordValidator(true, context.getString(R.string.change_password)).validate(loginInfo.password).isValid -> {
                requestFocus(context.getString(R.string.change_password))
                return false
            }

            !ConfirmPasswordValidator(/*true, */loginInfo.password).validate(loginInfo.confirmPassword).isValid -> {
                requestFocus(context.getString(R.string.verify_password))
                return false
            }
            else -> { return true }
        }
    }

  /*  Older validation
  fun validateForm(): Boolean {
        personalInfoViewModel.validateForm.value = true

        if (personalInfoViewModel.userInfo.validateMe() == null) {
            return false
        }
        if (!NotEmptyValidator("").validate(loginInfo.userName).isValid) {
            return false
        }
        if (loginInfo.password.isNotEmpty() && !ConfirmPasswordValidator(
                loginInfo.password.isEmpty(),
                loginInfo.password
            ).validate(loginInfo.confirmPassword).isValid
        ) {
            return false
        }

        return true
    }
*/
    fun save(context: Context) {
        validateForm.value = true
        if (!validateForm(context)) {
            return
        }
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateUserDetailsUseCase.invoke(
                UpdateMyDetailsRequest(
                    userId = user.userId,
                    name = personalInfoViewModel.userInfo.fullName,
                    userName = loginInfo.userName,
                    companyName = personalInfoViewModel.userInfo.companyName,
                    email = personalInfoViewModel.userInfo.email,
                    address = personalInfoViewModel.userInfo.address,
                    cell = formatPhoneNumber(personalInfoViewModel.userInfo.secondaryPhone),
                    phone = formatPhoneNumber(personalInfoViewModel.userInfo.primaryPhone),
                    city = personalInfoViewModel.userInfo.city,
                    state = personalInfoViewModel.userInfo.state?.abbreviation,
                    zipCode = personalInfoViewModel.userInfo.zipCode,
                    activeYn = user.activeYn,
                    deviceBillType = billingInfo.billType?.value,
                    manualDeviceCount = billingInfo.numberOfDevices,
                    password = loginInfo.password,
                    verifyPassword = loginInfo.confirmPassword,
                    roleId = user.roleId,
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Details updated successfully!!!"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }
}

data class BillingInfo(
    val numberOfDevices: String? = null,
    val billType: DropdownItem? = null
)

data class MyDataState(

    val dataState: DataState = DataState.Loading,
    val billTypesList: List<DropdownItem> = emptyList(),

    val contactsState: DataState = DataState.Idle,
    val contactsList: List<Contact> = emptyList(),

    )