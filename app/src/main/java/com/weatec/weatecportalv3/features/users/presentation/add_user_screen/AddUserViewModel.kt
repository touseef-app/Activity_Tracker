package com.weatec.weatecportalv3.features.users.presentation.add_user_screen

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.core.utils.formatPhoneNumber
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.users.data.api.AddUserRequest
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.users.domain.use_case.AddUserUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetDivisionAccessUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupsWmrcUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetTempDivisionAccessUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetRolesUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.weatec.weatecportalv3.features.users.domain.UserLoginInfo
import com.weatec.weatecportalv3.features.users.domain.UserPersonalInfo
import com.weatec.weatecportalv3.features.users.domain.ValidationResult
import com.weatec.weatecportalv3.features.users.domain.use_case.CheckUsernameAvailabilityUseCase
import com.weatec.weatecportalv3.features.users.presentation.component.LoginInformationViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.OtherInformationViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.PersonalInformationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddUserViewModel @Inject constructor(
    private val addUserUseCase: AddUserUseCase,
    private val getRolesUseCase: GetRolesUseCase,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getGroupsWmrcUseCase: GetGroupsWmrcUseCase,
    private val getDivisionAccessUseCase: GetDivisionAccessUseCase,
    private val getTempDivisionAccessUseCase: GetTempDivisionAccessUseCase,
    private val getAllStatesUseCase: GetAllStatesUseCase,
    private val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase,
//    private val getUserDetailUseCase: GetUserDetailUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)

    val personalInfoViewModel = PersonalInformationViewModel(false, getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(false, getRolesUseCase, checkUsernameAvailabilityUseCase)
    val otherInfoViewModel =
        OtherInformationViewModel(false, getCongregationGroupsUseCase, getWmrcGroupUseCase, getGroupsWmrcUseCase, getDivisionAccessUseCase, getTempDivisionAccessUseCase)

/*
    private val _primaryContactError = MutableStateFlow(false)
    val primaryContactError: StateFlow<Boolean> = _primaryContactError
    */
    private val _primaryContactError = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    val primaryContactError = _primaryContactError.asSharedFlow()

    private val _selectedContacts = MutableStateFlow<Map<ContactCategory, Contact>>(emptyMap())
    val selectedContacts: StateFlow<Map<ContactCategory, Contact>> = _selectedContacts

    init {
        // Auto populate Congregation and WMRC Group if user role is "WMRC"
//        if (AppState.currentUser.value?.role == "WMRC") {
//            getUserDetail(AppState.currentUser.value?.userId ?: 0)
//        }
    }

    fun setContactForCategory(category: ContactCategory, contact: Contact) {
        _selectedContacts.value = _selectedContacts.value.toMutableMap().apply {
            put(category, contact)
        }

        if (category == ContactCategory.PRIMARY && contact.contactId != 0) {
            /*
            _primaryContactError.value = false // Reset error on valid selection
            */
            _primaryContactError.tryEmit(false)// Reset error on valid selection
        }
    }

    private fun isAllContactsSelected(): Boolean {
        return ContactCategory.Companion.requiredCategories().all { it in _selectedContacts.value }
    }
    private fun getContactsToSubmit(): List<Contact> {
        return selectedContacts.value.map { (category, contact) ->
            contact.copy(refContactTypeCd = category.apiName)
        }
    }



    fun addUser(context: Context) {
        if (!validateForm(context)){
            return
        }
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            addUserUseCase.invoke(
                request = AddUserRequest(
                    activeYN = "Y",
                    name = personalInfoViewModel.userInfo.fullName,
                    company = personalInfoViewModel.userInfo.companyName,
                    email = personalInfoViewModel.userInfo.email,
                    address = personalInfoViewModel.userInfo.address,
                    state = personalInfoViewModel.userInfo.state?.abbreviation ?: "",
                    city = personalInfoViewModel.userInfo.city,
                    zip = personalInfoViewModel.userInfo.zipCode,
                    phone = formatPhoneNumber(personalInfoViewModel.userInfo.primaryPhone),
                    cell = formatPhoneNumber(personalInfoViewModel.userInfo.secondaryPhone),

                    userName = loginInfoViewModel.loginInfo.userName,
                    password = loginInfoViewModel.loginInfo.password,
                    confirmPassword = loginInfoViewModel.loginInfo.confirmPassword,
                    roleId = loginInfoViewModel.loginInfo.userType?.id ?: 0,

                    congregation = otherInfoViewModel.otherInfo.congregationGroup?.groupId ?: 0,
                    wmrcGroupType = otherInfoViewModel.otherInfo.wmrcGroup?.type ?: "",
//                    divisionAccess = otherInfoViewModel.otherInfo.temporaryDivisionAccess.mapNotNull { it.groupId },
                    divisionAccess = otherInfoViewModel.otherInfo.divisionAccess.mapNotNull { it.value },
                    manualDeviceCount = try {
                        otherInfoViewModel.otherInfo.billableDevice.toInt()
                    } catch (e: Exception) {
                        ""
                    },
                    billable = if (otherInfoViewModel.otherInfo.autoDeviceBilling) "1" else "0",
                    note = otherInfoViewModel.otherInfo.note,
                    contacts = getContactsToSubmit(),
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("User added successfully"))
            }.onFailure {

                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }


//    fun validateForm(): Boolean{
//        loginInfoViewModel.validateForm.value = true
//        personalInfoViewModel.validateForm.value = true
//        otherInfoViewModel.validateForm.value = true
//
//        val isPrimaryContactSelected = ContactCategory.PRIMARY in _selectedContacts.value
//        _primaryContactError.value = !isPrimaryContactSelected
//
//        return (/*personalInfoViewModel.userInfo.validateMe() != null
//                && loginInfoViewModel.loginInfo.validateMe() != null
//                && otherInfoViewModel.otherInfo.validateMe() != null
//                && */isAllContactsSelected() )
//    }
    fun validateForm(context: Context): Boolean {
        loginInfoViewModel.validateForm.value = true
        personalInfoViewModel.validateForm.value = true
        otherInfoViewModel.validateForm.value = true

        val personalInfoValidation : ValidationResult<UserPersonalInfo> = personalInfoViewModel.userInfo.validateAndFindInvalidField(context)
        personalInfoValidation.focusFieldKey?.let {
            personalInfoViewModel.requestFocus(it)
            return false
        }
        val loginInfoValidation : ValidationResult<UserLoginInfo> = loginInfoViewModel.loginInfo.validateMe(context)
        loginInfoValidation.focusFieldKey?.let {
            loginInfoViewModel.requestFocus(it)
            return false
        }
        loginInfoViewModel.usernameError.value?.let {
            loginInfoViewModel.requestFocus("userName")
            return false
        }

        val otherInfo = otherInfoViewModel.otherInfo.validateAndFindInvalidField(context)
        otherInfo.focusFieldKey?.let {
            otherInfoViewModel.requestFocus(it)
            return false
        }

        val isPrimaryContactSelected = ContactCategory.PRIMARY in _selectedContacts.value
    if(!isPrimaryContactSelected){
        _primaryContactError.tryEmit(true)
    }
        return isAllContactsSelected()
    }


/*
    private fun getUserDetail(userId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserDetailUseCase.invoke(userId = userId, primaryCongregation = "Y")
                .onSuccess { data ->
                    if (data.isEmpty()){
                        _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("User details are empty!"))
                    }else{
                        _uiEvent.emit(DefaultUiEvent.Success)
                        data.first().groupId?.let { id ->
                            otherInfoViewModel.getWmrcGroupList(id, forDialog = false, true)
                        }
                        data.first().group?.let {
                            otherInfoViewModel.otherInfo =
                                otherInfoViewModel.otherInfo.copy(congregationGroup = data.first().group)
                        }
                    }

                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }
*/


}
