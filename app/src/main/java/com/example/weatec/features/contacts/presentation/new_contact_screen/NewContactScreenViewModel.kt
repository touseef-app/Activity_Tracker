package com.example.weatec.features.contacts.presentation.new_contact_screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.contacts.domain.usecase.AddNewContactUseCase
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.onSuccess

@HiltViewModel
class NewContactScreenViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
    private val addNewContactUseCase: AddNewContactUseCase,
) : ViewModel() {

    private var _addNewContactState = MutableStateFlow(AddNewContactState())
    val addNewContactState = _addNewContactState.asStateFlow()

    val showLoader =  mutableStateOf(true)
    var contactInfo by mutableStateOf(ContactInfo())

    init {
        viewModelScope.launch {
            delay(100)
            getStatesList()
        }
    }

    fun requiredFieldValidation(value : String): String?{
        return if (value.isEmpty()) {
            "Field is required"
        } else {
            null
        }
    }

    var fullName = mutableStateOf("")
    var companyName = mutableStateOf("")
    var email = mutableStateOf("")
    var alternateEmail = mutableStateOf("")
    var address = mutableStateOf("")
    var state = mutableStateOf("")
    var city = mutableStateOf("")
    var zipCode = mutableStateOf("")
    var primaryPhone = mutableStateOf("")
    var secondaryPhone = mutableStateOf("")

    private fun getStatesList() {
        setStatesListState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getAllStatesUseCase.invoke()
                .onSuccess {
                    setStatesListState(DataState.Success, it)
                }
                .onFailure {
                    setStatesListState(DataState.Error(it.message ?: ""), emptyList())
                }
        }
    }
    private fun setStatesListState(state: DataState, data: List<StateData>) {
        _addNewContactState.update {
            it.copy(statesListState = state, statesList = data)
        }
    }

    fun addNewContact() {
        setAddContactState(DataState.Loading, null)
        viewModelScope.launch {
            addNewContactUseCase.invoke(
                Contact(
                    activeYN = "Y",
                    address = contactInfo.address,
                    cell = contactInfo.secondaryPhone,
                    city = contactInfo.city,
                    companyName = contactInfo.companyName,
                    email = contactInfo.email,
                    alternateEmail = contactInfo.alternateEmail,
                    name = contactInfo.fullName,
                    phone = contactInfo.primaryPhone,
                    state = contactInfo.state.abbreviation,
                    zipCode = contactInfo.zipCode,
                )
            )
                .onSuccess {
                    setAddContactState(DataState.Loading, it)
                }
                .onFailure {
                    setAddContactState(DataState.Error(it.message ?: ""), null)
                }
        }
    }
    private fun setAddContactState(state: DataState, data: Contact?) {
        _addNewContactState.update {
            it.copy(addContactsState = state, addedContact = data)
        }
    }
}
data class AddNewContactState(

    val statesListState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),

    val addContactsState: DataState = DataState.Loading,
    val addedContact: Contact? = null,
)

data class ContactInfo(
    val fullName: String = "",
    val companyName: String = "",
    val email: String = "",
    val alternateEmail: String = "",
    val address: String = "",
    val state: StateData = StateData(),
    val city: String = "",
    val zipCode: String = "",
    val primaryPhone: String = "",
    val secondaryPhone: String = "",
)