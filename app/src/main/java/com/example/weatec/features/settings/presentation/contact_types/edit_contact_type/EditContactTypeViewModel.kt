package com.example.weatec.features.settings.presentation.contact_types.edit_contact_type

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.domain.usecase.GetContactTypeUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateContactTypeUseCase
import com.example.weatec.features.settings.navigation.EditContactTypeDetails
import com.example.weatec.features.settings.navigation.EditRefLevelDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditContactTypeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getContactTypeUseCase: GetContactTypeUseCase,
    private val updateContactTypeUseCase: UpdateContactTypeUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var name = mutableStateOf<String?>(null)
    var enableYN = mutableStateOf<String?>(null)

    private var contactType: ContactType? = null

    init {
        val type: String = savedStateHandle.toRoute<EditContactTypeDetails>().type
        getDetails(type)
    }

    private fun populate() {
        if (contactType != null) {
            name.value = contactType?.name ?: ""
            enableYN.value = contactType?.activeYN ?: ""
        }
    }

    private fun getDetails(type: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getContactTypeUseCase.invoke(type).onSuccess {
                contactType = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (contactType != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateContactTypeUseCase.invoke(
                    contactType!!.copy(
                        name = name.value,
                        activeYN = enableYN.value,
                    )
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Contact type updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

}