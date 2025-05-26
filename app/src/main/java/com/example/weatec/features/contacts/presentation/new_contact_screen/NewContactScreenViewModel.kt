package com.example.weatec.features.contacts.presentation.new_contact_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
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