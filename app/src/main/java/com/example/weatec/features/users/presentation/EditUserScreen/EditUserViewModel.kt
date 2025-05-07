package com.example.weatec.features.users.presentation.EditUserScreen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.users.data.ChurchDirectoryLogin
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EditUserViewModel @Inject constructor(

) : ViewModel() {

    val personalInfoViewModel = PersonalInformationViewModel()
    val loginInfoViewModel = LoginInformationViewModel()
    val otherInfoViewModel = OtherInformationViewModel()

}