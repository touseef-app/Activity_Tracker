package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import javax.inject.Inject

class OtherInformationViewModel @Inject constructor(
) : ViewModel() {

    var billableDevicesCount = mutableStateOf("")
    var congregation = mutableStateOf("")
    var wmrcGroup = mutableStateOf("")
    var note = mutableStateOf("")
    var tempDivisionAccess = mutableStateOf("")

    var autoDeviceBilling = mutableStateOf(false)

}