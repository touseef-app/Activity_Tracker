package com.example.weatec.features.congregation_groups.presentation.user_groups

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.utils.formatPhoneNumber
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.UserGroupsFilters
import com.example.weatec.features.congregation_groups.data.api.GetUserGroupsRequest
import com.example.weatec.features.congregation_groups.domain.use_case.GetUserGroupsUseCase
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactsListFilters
import com.example.weatec.features.contacts.data.api.GetContactsRequest
import com.example.weatec.features.contacts.domain.usecase.GetContactsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class UserGroupsListViewModel @Inject constructor(
    val getUserGroupsUseCase: GetUserGroupsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _userGroups = mutableStateOf<List<CongregationGroup>>(emptyList())
    val userGroups: State<List<CongregationGroup>> = _userGroups

    private var _selectedFilters = mutableStateOf(UserGroupsFilters())
    val selectedFilters = _selectedFilters

    init {
        getGroupsList(currentPage)
    }

    fun updateFilters(newFilters: UserGroupsFilters) {
        _selectedFilters.value = newFilters
        _userGroups.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = UserGroupsFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            getGroupsList(currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getGroupsList(currentPage)
    }

    fun getGroupsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserGroupsUseCase.invoke(
                GetUserGroupsRequest(
                    name = _selectedFilters.value.name?.let { "like:$it" },
                    page = page,
                )
            ).onSuccess { result ->
                _userGroups.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun groupDeleted(groupId: Int) {
        _userGroups.value = _userGroups.value.filterNot { it.groupId == groupId }
    }
}