package com.example.weatec.features.contacts.presentation.new_contact_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.core.utils.formatPhoneNumber
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactInfo
import com.example.weatec.features.contacts.data.toContact
import com.example.weatec.features.contacts.domain.usecase.AddNewContactUseCase
import com.example.weatec.features.devices.presentation.device_details_screen.SuccessWithMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewContactScreenViewModel @Inject constructor(
    private val addNewContactUseCase: AddNewContactUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)

    fun onSave(contactInfo: ContactInfo) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            addNewContactUseCase.invoke(
                contactInfo.toContact()
            ).onSuccess {
                _uiEvent.emit(SuccessWithMessage("Contact added successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }
}

