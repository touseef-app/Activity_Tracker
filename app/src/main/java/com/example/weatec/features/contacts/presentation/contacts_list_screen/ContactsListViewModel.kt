package com.example.weatec.features.contacts.presentation.contacts_list_screen

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.features.contacts.data.api.GetContactsRequest
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.contacts.domain.usecase.GetContactsUseCase
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.DropdownItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsListViewModel @Inject constructor(
    val getContactsUseCase: GetContactsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _contacts = mutableStateOf<List<Contact>>(emptyList())
    val contacts: State<List<Contact>> = _contacts

    private var _selectedFilters = mutableStateOf(ContactsListFilters())
    val selectedFilters = _selectedFilters

    init {
        getContactsList()
    }

    fun updateFilters(newFilters: ContactsListFilters) {
        _selectedFilters.value = newFilters
        _contacts.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = ContactsListFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            currentPage += 1
            getContactsList()
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getContactsList()
    }

    fun getContactsList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getContactsUseCase.invoke(
                GetContactsRequest(
                    name = _selectedFilters.value.userName?.let { "like:$it" },
                    companyName = _selectedFilters.value.companyName?.let { "like:$it" },
                    email = _selectedFilters.value.email,
                    phone = _selectedFilters.value.phone,
                    cell = _selectedFilters.value.cell,
                    address = _selectedFilters.value.address?.let { "like:$it" },
                    city = _selectedFilters.value.city?.let { "like:$it" },
                    state = _selectedFilters.value.state?.abbreviation,
                    zipCode = _selectedFilters.value.zip?.let { "like:$it" },
                    page = currentPage,
                )
            ).onSuccess { result ->
                _contacts.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                currentPage -= 1
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}