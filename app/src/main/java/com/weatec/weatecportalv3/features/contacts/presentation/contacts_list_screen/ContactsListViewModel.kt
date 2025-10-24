package com.weatec.weatecportalv3.features.contacts.presentation.contacts_list_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.utils.formatPhoneNumber
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactsListFilters
import com.weatec.weatecportalv3.features.contacts.data.api.GetContactsRequest
import com.weatec.weatecportalv3.features.contacts.domain.usecase.GetContactsUseCase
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
        getContactsList(currentPage)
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
        if (currentPage < totalPages && !showLoader.value) {
            getContactsList(currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getContactsList(currentPage)
    }

    fun getContactsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getContactsUseCase.invoke(
                GetContactsRequest(
                    name = _selectedFilters.value.userName?.let { "like:$it" },
                    companyName = _selectedFilters.value.companyName?.let { "like:$it" },
                    email = _selectedFilters.value.email,
                    phone = if (_selectedFilters.value.phone != null) formatPhoneNumber(
                        _selectedFilters.value.phone!!
                    ) else null,
                    cell = if (_selectedFilters.value.cell != null) formatPhoneNumber(
                        _selectedFilters.value.cell!!
                    ) else null,
                    address = _selectedFilters.value.address?.let { "like:$it" },
                    city = _selectedFilters.value.city?.let { "like:$it" },
                    state = _selectedFilters.value.state?.abbreviation,
                    zipCode = _selectedFilters.value.zip?.let { "like:$it" },
                    page = page,
                )
            ).onSuccess { result ->
                _contacts.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun contactDeleted(contactId: Int) {
        _contacts.value = _contacts.value.filterNot { it.contactId == contactId }
    }
}