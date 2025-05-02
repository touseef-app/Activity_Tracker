package com.example.weatec.features.users.presentation.AddUserScreen

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import com.example.weatec.features.users.presentation.component.LoginInformation
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformation
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddUserViewModel @Inject constructor(

) : ViewModel() {

    val personalInfoViewModel = PersonalInformationViewModel()

    val loginInfoViewModel = LoginInformationViewModel()
    val otherInfoViewModel = OtherInformationViewModel()

}