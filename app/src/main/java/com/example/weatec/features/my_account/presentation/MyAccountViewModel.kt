package com.example.weatec.features.my_account.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.core.utils.ConfirmPasswordValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.formatPhoneNumber
import com.example.weatec.core.utils.unformatPhoneNumber
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.domain.use_case.GetUserDevicesUseCase
import com.example.weatec.features.my_account.data.api.UpdateMyDetailsRequest
import com.example.weatec.features.my_account.domain.use_case.GetBillTypesUseCase
import com.example.weatec.features.my_account.domain.use_case.GetMyContactsUseCase
import com.example.weatec.features.my_account.domain.use_case.GetUserDetailsUseCase
import com.example.weatec.features.my_account.domain.use_case.UpdateUserDetailsUseCase
import com.example.weatec.features.users.domain.UserLoginInfo
import com.example.weatec.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import com.example.weatec.features.users.presentation.component.ChurchDirectoryLoginsViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import com.example.weatec.features.users.presentation.edit_user_screen.TabInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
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

    fun save() {
        if (!validateForm()) {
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