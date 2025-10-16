package com.weatec.weatecportalv3.features.contacts.presentation.contacts_filter_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.PhoneValidator
import com.weatec.weatecportalv3.features.contacts.data.ContactsListFilters
import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsFilterViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(ContactsFilterState())
    val filtersState = _filtersState.asStateFlow()

    var userName = mutableStateOf<String?>(null)
    var companyName = mutableStateOf<String?>(null)
    var email = mutableStateOf<String?>(null)
    var phone = mutableStateOf<String?>(null)
    var cell = mutableStateOf<String?>(null)
    var address = mutableStateOf<String?>(null)
    var city = mutableStateOf<String?>(null)
    var state = mutableStateOf<StateData?>(null)
    var zip = mutableStateOf<String?>(null)

    init {
        getStatesList()
    }

    fun populateFilters(filters: ContactsListFilters) {
        userName.value = filters.userName
        companyName.value = filters.companyName
        email.value = filters.email
        phone.value = filters.phone
        cell.value = filters.cell
        address.value = filters.address
        city.value = filters.city
        state.value = filters.state
        zip.value = filters.zip
    }

    fun onSave(): ContactsListFilters? {
        if (
            phone.value != null && !PhoneValidator().validate(phone.value!!).isValid ||
            cell.value != null && !PhoneValidator().validate(cell.value!!).isValid ||
            email.value != null && !EmailValidator().validate(email.value!!).isValid
        ) {
            return null
        }
        return ContactsListFilters(
            userName.value,
            companyName.value,
            email.value,
            phone.value,
            cell.value,
            address.value,
            city.value,
            state.value,
            zip.value
        )
    }

    private fun getStatesList() {
        viewModelScope.launch {
            getAllStatesUseCase.invoke().onSuccess {
                setRolesState(DataState.Success, it)
            }.onFailure {
                setRolesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setRolesState(state: DataState, data: List<StateData>) {
        _filtersState.update {
            it.copy(statesState = state, statesList = data)
        }
    }

}

data class ContactsFilterState(

    val statesState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),
)