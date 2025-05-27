package com.example.weatec.features.contacts.presentation.contact_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactInfo
import com.example.weatec.features.contacts.data.toContact
import com.example.weatec.features.contacts.domain.usecase.DeleteContactUseCase
import com.example.weatec.features.contacts.domain.usecase.GetContactDetailsUseCase
import com.example.weatec.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.example.weatec.features.contacts.navigation.ContactDetails
import com.example.weatec.features.devices.presentation.device_details_screen.RecordDeleted
import com.example.weatec.features.devices.presentation.device_details_screen.SuccessWithMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getContactDetailsUseCase: GetContactDetailsUseCase,
    private val updateContactDetailsUseCase: UpdateContactDetailsUseCase,
    private val deleteContactUseCase: DeleteContactUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _detailsState = MutableStateFlow(ContactDetailsState())
    val detailsState = _detailsState.asStateFlow()
    private var contactId: Int = 0

    init {
        val details: ContactDetails = savedStateHandle.toRoute<ContactDetails>()
        contactId = details.id
    }

    fun getDetails() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getContactDetailsUseCase.invoke(contactId).onSuccess {
                    setContactDetailsState(DataState.Success, it)
                    _uiEvent.emit(DefaultUiEvent.Success)
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
        }
    }

    private fun setContactDetailsState(state: DataState, data: Contact) {
        _detailsState.update {
            it.copy(contact = data)
        }
    }

    fun deleteContact() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteContactUseCase.invoke(contactId).onSuccess {
                _uiEvent.emit(RecordDeleted("Contact deleted successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave(contactInfo: ContactInfo) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateContactDetailsUseCase.invoke(contactInfo.toContact().copy(
                _method = "PUT"
            ))
                .onSuccess {
                    _uiEvent.emit(SuccessWithMessage("Contact updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
        }
    }
}

data class ContactDetailsState(

    val contact: Contact? = null

)