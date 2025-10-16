package com.weatec.weatecportalv3.features.users.presentation.user_contacts_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserContactsUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.RemoveUserContactUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.UpdateUserContactUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class UserContactsViewModel @Inject constructor(
    private val getUserContactsUseCase: GetUserContactsUseCase,
    private val updateUserContactUseCase: UpdateUserContactUseCase,
    private val updateContactUseCase: UpdateContactDetailsUseCase,
    private val removeUserContactUseCase: RemoveUserContactUseCase,
    private val userId: Int,
) : ViewModel() {

//    private var _userContactsState = MutableStateFlow(UserContactsState())
//    val userContactsState = _userContactsState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _selectedContacts = MutableStateFlow<Map<ContactCategory, Contact>>(emptyMap())
    val selectedContacts: StateFlow<Map<ContactCategory, Contact>> = _selectedContacts

    var showLoader =  mutableStateOf(false)

    init {
        viewModelScope.launch {
            delay(100)
            getUserContactsList(userId = userId)
        }
    }

    fun setContactForCategory(category: ContactCategory, contact: Contact) {
        _selectedContacts.value = _selectedContacts.value.toMutableMap().apply {
            put(category, contact)
        }
    }

    private fun getUserContactsList(userId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            showLoader.value = true
            getUserContactsUseCase.invoke(userId = userId, activeYN = "Y")
                .onSuccess { result ->
                    _selectedContacts.value = result.data ?: emptyMap()
                    _uiEvent.emit(DefaultUiEvent.Success)
                    showLoader.value = false
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message?: "Unable to fetch user contacts"))
                    showLoader.value = false
                }
        }
    }

    fun updateUserContact(category: ContactCategory, contact: Contact) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            showLoader.value = true
            updateUserContactUseCase.invoke(userId = userId.toString(), activeYN = "Y", refContactTypeCd = category.apiName, contactId = contact.contactId)
                .onSuccess { result ->
                    setContactForCategory(category = category, contact = contact)
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
                    showLoader.value = false
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message?: "Unable to update user's contact"))
                    showLoader.value = false
                }
        }
    }

    fun updateContact(category: ContactCategory, contact: Contact) {
        val check = if (contact.smsAlertYN == "Y") "N" else "Y"
        val newContact = contact.copy(smsAlertYN = check, _method = "PUT")
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            showLoader.value = true
            updateContactUseCase.invoke(newContact)
                .onSuccess { result ->
                    setContactForCategory(category = category, contact = newContact.copy(_method = null))
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Contact updated successfully"))
                    showLoader.value = false
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message?: "Unable to update contact"))
                    showLoader.value = false
                }
        }
    }

    fun removeUserContact(category: ContactCategory, contactId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            showLoader.value = true
            removeUserContactUseCase.invoke(userId = userId.toString(), refContactTypeCd = category.apiName, contactId = contactId)
                .onSuccess { result ->
                    setContactForCategory(category = category, contact = Contact())
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
                    showLoader.value = false
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message?: "Unable to update contact"))
                    showLoader.value = false
                }
        }
    }
//    private fun updateUseRulesState(state: DataState) {
//        _userRulesState.update { it.copy(dataState = state) }
//    }
//    private fun updateUserContactsList(data: List<UserContactData>) {
//        _userContactsState.update { it.copy(contactsList = it.contactsList + data) }
//    }

}


//data class UserContactsState(
//    val contactsList: List<UserContactData> = emptyList(),
//)