package com.example.weatec.features.users.presentation.UsersListScreen

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.data.UsersListFilters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsersListViewModel @Inject constructor(
) : ViewModel() {

    init {
        Log.d("ViewModel", "UsersListViewModel init")
    }

    private val _selectedFilters = mutableStateOf(UsersListFilters())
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
    val users: State<List<User>> = _users

}