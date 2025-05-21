package com.example.weatec.features.users.presentation.users_list_screen

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.Role
import com.example.weatec.core.data.api.User
import com.example.weatec.features.users.data.UsersListFilters
import com.example.weatec.features.users.data.api.GetUsersRequest
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.domain.use_case.GetUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsersListViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
    private val getRolesUseCase: GetRolesUseCase,
) : ViewModel() {

    var showLoader =  mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()


    private var _userType = mutableStateOf<List<Role>>(emptyList())
    val userType: State<List<Role>> = _userType

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _users = mutableStateOf<List<User>>(emptyList())
    val users: State<List<User>> = _users

    private var _selectedFilters = mutableStateOf(UsersListFilters())
    val selectedFilters = _selectedFilters

    init {
        Log.d("ViewModel", "UsersListViewModel init")
        viewModelScope.launch {
            delay(100)
            getRolesList()
            if(_selectedFilters.value.userName == null || _selectedFilters.value.userName == ""){
                Log.d("MainClass","userName is empty, updateFilter not called so calling getUsersList")
                getUsersList()
            }
        }

    }


    fun updateFilters(userName: String?, companyName: String?, userType: Role?) {
        Log.d("MainClass","updateFilters called")
        _selectedFilters.value = UsersListFilters(userName = userName, companyName = companyName, selectedUserType = userType)
        _users.value = emptyList()
        resetList()
    }
/*    private val _selectedFilters = mutableStateOf(UsersListFilters())
    val selectedFilters = _selectedFilters

    fun updateFilters(newFilters: UsersListFilters) {
        _selectedFilters.value = newFilters
    }

    private val _users = mutableStateOf<List<User>>(
        listOf(
            User("Jonathan", UserType.ADMIN),
            User("Jonathan", UserType.WMRC),
            User("Jonathan", UserType.USER),
            User("Jonathan", UserType.APP_REVIEW),
            User("Jonathan", UserType.INITIAL_REVIEW),
        )
    )
    val users: State<List<User>> = _users*/

    fun loadNextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage += 1
            getUsersList()
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getUsersList()
    }


    fun getUsersList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUsersUseCase.invoke(
                GetUsersRequest(
                    name = _selectedFilters.value.userName?.let { "like:$it" },
                    companyName = _selectedFilters.value.companyName?.let { "like:$it" },
                    roleId = _selectedFilters.value.selectedUserType?.id,
                    page = currentPage,
                    perPage = 10
                )
            ).onSuccess { result ->
                _users.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                Log.e("MainClass", "onFailure = ${error.message}")
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    private fun getRolesList() {
        viewModelScope.launch {
            getRolesUseCase.invoke(false).onSuccess {
                _userType.value = it
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }
}