package com.example.weatec.core.domain.state

import com.example.weatec.core.data.api.CurrentUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AppState {

    var userToken: String = ""
//    var currentUser: CurrentUser = CurrentUser()
    private val _currentUser = MutableStateFlow<CurrentUser?>(null)
    val currentUser: StateFlow<CurrentUser?> = _currentUser

    fun setCurrentUser(currentUser: CurrentUser) {
        _currentUser.value = currentUser
    }
}