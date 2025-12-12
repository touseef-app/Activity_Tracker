package com.weatec.weatecportalv3.features.contacts.presentation.new_contact_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactInfo
import com.weatec.weatecportalv3.features.contacts.data.toContact
import com.weatec.weatecportalv3.features.contacts.domain.usecase.AddNewContactUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewContactScreenViewModel @Inject constructor(
    private val addNewContactUseCase: AddNewContactUseCase,
    private val updateContactUseCase: UpdateContactDetailsUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    var newlyAddedContact: Contact? = null

    fun onSave(contactInfo: ContactInfo) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            addNewContactUseCase.invoke(
                contactInfo.toContact()
            ).onSuccess { result ->
                newlyAddedContact = result
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Contact added successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onUpdateContact(contactInfo: ContactInfo, smsAlertYN: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateContactUseCase.invoke(
                contactInfo.toContact().copy(
                    _method = "PUT",
                    smsAlertYN = smsAlertYN
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Contact Updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }


}

