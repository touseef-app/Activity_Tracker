package com.weatec.weatecportalv3.features.contacts.presentation.contact_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactInfo
import com.weatec.weatecportalv3.features.contacts.data.ContactLinkUser
import com.weatec.weatecportalv3.features.contacts.data.toContact
import com.weatec.weatecportalv3.features.contacts.domain.usecase.DeleteContactUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetContactDetailsUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetContactLinkedUsersUseCase
import com.weatec.weatecportalv3.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.weatec.weatecportalv3.features.contacts.navigation.ContactDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class ContactDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getContactDetailsUseCase: GetContactDetailsUseCase,
    private val updateContactDetailsUseCase: UpdateContactDetailsUseCase,
    private val deleteContactUseCase: DeleteContactUseCase,
    private val getContactLinkedUsersUseCase: GetContactLinkedUsersUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _detailsState = MutableStateFlow(ContactDetailsState())
    val detailsState = _detailsState.asStateFlow()
    private val dataStateMutex = Mutex()
    private var contactId: Int = 0

    init {
        val details: ContactDetails = savedStateHandle.toRoute<ContactDetails>()
        contactId = details.id
    }

    fun getDetails() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getLinkedUsers()
            getContactDetailsUseCase.invoke(contactId).onSuccess {
                setContactDetailsState(it)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun getLinkedUsers() {
        viewModelScope.launch {
            setContactLinkedUsersState(DataState.Loading, emptyList())
            getContactLinkedUsersUseCase.invoke(contactId).onSuccess {
                setContactLinkedUsersState(DataState.Success, it)
            }.onFailure {
                setContactLinkedUsersState(
                    DataState.Error(it.message ?: "Error Occurred"), emptyList()
                )
            }
        }
    }

    private suspend fun setContactDetailsState(data: Contact) {
        dataStateMutex.withLock {
            _detailsState.update {
                it.copy(contact = data)
            }
        }
    }

    private suspend fun setContactLinkedUsersState(state: DataState, data: List<ContactLinkUser>) {
        dataStateMutex.withLock {
            _detailsState.update {
                it.copy(linkedUsers = data, linkedUsersState = state)
            }
        }
    }

    fun deleteContact() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteContactUseCase.invoke(contactId).onSuccess {
                _uiEvent.emit(DefaultUiEvent.RecordDeleted("Contact deleted successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave(contactInfo: ContactInfo) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateContactDetailsUseCase.invoke(
                contactInfo.toContact().copy(
                    _method = "PUT"
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Contact updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }
}

data class ContactDetailsState(

    val contact: Contact? = null,

    val linkedUsersState: DataState = DataState.Loading,
    val linkedUsersState2: UiEvent = DefaultUiEvent.SuccessWithMessage(""),
    val linkedUsers: List<ContactLinkUser> = emptyList()

)