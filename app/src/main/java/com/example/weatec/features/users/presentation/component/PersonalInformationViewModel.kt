package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

class PersonalInformationViewModel @Inject constructor(
) : ViewModel() {

    var fullName = mutableStateOf("")
    var companyName = mutableStateOf("")
    var email = mutableStateOf("")
    var address = mutableStateOf("")
    var state = mutableStateOf("")
    var city = mutableStateOf("")
    var zipCode = mutableStateOf("")
    var primaryPhone = mutableStateOf("")
    var secondaryPhone = mutableStateOf("")
    var userType = mutableStateOf("")
    var userName = mutableStateOf("")
    var password = mutableStateOf("")
    var lastLogins = mutableStateOf("")

//    var billableDevicesCount = mutableStateOf("")
//    var congregation = mutableStateOf("")
//    var wmrcGroup = mutableStateOf("")
//    var note = mutableStateOf("")
//    var tempDivisionAccess = mutableStateOf("")
//
//    var autoDeviceBilling = mutableStateOf(false)

}