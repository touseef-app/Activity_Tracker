package com.example.weatec.features.users.presentation.NewContactScreen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NewContactScreenViewModel @Inject constructor(

) : ViewModel() {

    var fullName = mutableStateOf("")
    var companyName = mutableStateOf("")
    var email = mutableStateOf("")
    var alternateEmail = mutableStateOf("")
    var address = mutableStateOf("")
    var state = mutableStateOf("")
    var city = mutableStateOf("")
    var zipCode = mutableStateOf("")
    var primaryPhone = mutableStateOf("")
    var secondaryPhone = mutableStateOf("")

}