package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import javax.inject.Inject

class LoginInformationViewModel @Inject constructor(
) : ViewModel() {

    var state = mutableStateOf("")
    var userType = mutableStateOf("")
    var userName = mutableStateOf("")
    var password = mutableStateOf("")
    var confirmPassword = mutableStateOf("")

}