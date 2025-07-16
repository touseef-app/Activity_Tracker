package com.example.weatec.features.users.presentation.add_user_screen

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.core.utils.formatPhoneNumber
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.users.data.api.AddUserRequest
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.features.users.domain.use_case.AddUserUseCase
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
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
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)

    val personalInfoViewModel = PersonalInformationViewModel(false, getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(false, getRolesUseCase)
    val otherInfoViewModel = OtherInformationViewModel(false, getCongregationGroupsUseCase,getWmrcGroupUseCase)

    private val _primaryContactError = MutableStateFlow(false)
    val primaryContactError: StateFlow<Boolean> = _primaryContactError

    private val _selectedContacts = MutableStateFlow<Map<ContactCategory, Contact>>(emptyMap())
    val selectedContacts: StateFlow<Map<ContactCategory, Contact>> = _selectedContacts

    init {
        Log.d("MainClass","AddUserViewModel init called")
    }

    fun setContactForCategory(category: ContactCategory, contact: Contact) {
        _selectedContacts.value = _selectedContacts.value.toMutableMap().apply {
            put(category, contact)
        }

        if (category == ContactCategory.PRIMARY && contact.contactId != 0) {
            _primaryContactError.value = false // Reset error on valid selection
        }
    }

    private fun isAllContactsSelected(): Boolean {
        return ContactCategory.requiredCategories().all { it in _selectedContacts.value }
    }
    private fun getContactsToSubmit(): List<Contact> {
        return selectedContacts.value.map { (category, contact) ->
            contact.copy(refContactTypeCd = category.apiName)
        }
    }



    fun addUser() {
        if (!validateForm()){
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
                    divisionAccess = otherInfoViewModel.otherInfo.temporaryDivisionAccess.mapNotNull { it.groupId },
                    manualDeviceCount = try{ otherInfoViewModel.otherInfo.billableDevice.toInt() }catch (e: Exception){""},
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


    fun validateForm(): Boolean{
        loginInfoViewModel.validateForm.value = true
        personalInfoViewModel.validateForm.value = true
        otherInfoViewModel.validateForm.value = true

        val isPrimaryContactSelected = ContactCategory.PRIMARY in _selectedContacts.value
        _primaryContactError.value = !isPrimaryContactSelected

        return (personalInfoViewModel.userInfo.validateMe() != null
                && loginInfoViewModel.loginInfo.validateMe() != null
                && otherInfoViewModel.otherInfo.validateMe() != null
                && isAllContactsSelected() )
    }


}
