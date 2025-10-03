package com.example.weatec.features.auth.presentation.forgotpassword

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.features.auth.data.api.PhoneDetail
import com.example.weatec.features.auth.data.api.Username
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.features.auth.domain.use_case.ForgotPasswordUseCase
import com.example.weatec.features.auth.domain.use_case.GetPhonesListUseCase
import com.example.weatec.features.auth.domain.use_case.GetUsernamesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val getUsernamesUseCase: GetUsernamesUseCase,
    private val getPhonesListUseCase: GetPhonesListUseCase,
    ) : ViewModel() {
        init { }
    private var getUsernameJob: Job? = null
    var showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)
    val username = mutableStateOf<Username?>(null)
    val isLoadingUsername = mutableStateOf(false)

    private var _forgotPassState = MutableStateFlow(ForgotPassState())
    val forgotPassState = _forgotPassState.asStateFlow()

    var forgotPasswordInfo by mutableStateOf(ForgotPasswordInfo())
    val recoveryOptions = listOf("Username", "Email")

    fun validateForm(){
        validateForm.value = true
        val validationResult = when (forgotPasswordInfo.recoveryOption) {
            "Email" -> forgotPasswordInfo.validateWithEmail()
            else -> forgotPasswordInfo.validateMe()
        }

        validationResult?.let {
            forgotPassword()
        }
//        if(forgotPasswordInfo.validateMe() != null){
//            forgotPassword()
//        }

    }
    private fun forgotPassword() {
        updateSendOtpState(DataState.Loading)
        viewModelScope.launch {
            forgotPasswordUseCase.invoke(
                username = forgotPasswordInfo.userName ?: "",
                phone = forgotPasswordInfo.phone?.phoneKey ?: "",
                email = forgotPasswordInfo.email,
                resendToken = false
                )
                .onSuccess {
                    updateSendOtpState(DataState.SuccessWithMessage(it))
                }
                .onFailure {
                    updateSendOtpState(DataState.Error(it.message ?: "Something went wrong"))
                }
        }
    }

    private fun updateSendOtpState(state: DataState) {
        _forgotPassState.update { it.copy(sendOtpDataState = state) }
    }

    fun onEmailChanged(email: String) {
        forgotPasswordInfo = forgotPasswordInfo.copy(email = email)
        getUsernameJob?.cancel()
        getUsernameJob = viewModelScope.launch {
            delay(1000L)
            if (EmailValidator().validate(email).isValid) {
                getUsernames()
            }
        }
    }

    fun onUsernameChanged(userName: String) {
        forgotPasswordInfo = forgotPasswordInfo.copy(userName = userName)
        getUsernameJob?.cancel()
        getUsernameJob = viewModelScope.launch {
            delay(1000L)
            if (NotEmptyValidator("").validate(userName).isValid) {
                getPhones()
            }
        }
    }

    private fun getUsernames() {
        updateUsernamesState(DataState.Loading, emptyList())
        isLoadingUsername.value = true
        viewModelScope.launch {
            getUsernamesUseCase.invoke(
                email = forgotPasswordInfo.email ?: "",
                )
                .onSuccess {
                    isLoadingUsername.value = false
                    val state = if (it.isEmpty()) DataState.NoDataFound else DataState.Success
                    updateUsernamesState(state, it)
                }
                .onFailure {
                    isLoadingUsername.value = false
                    updateUsernamesState(DataState.Error(it.message ?: "Something went wrong"), emptyList())
                }
        }
    }

    fun updateUsernamesState(state: DataState, data: List<Username>) {
        _forgotPassState.update { it.copy(usernameDataState = state, usernamesList = data) }
    }

    fun getPhones() {
        updatePhonesState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getPhonesListUseCase.invoke(
                username = forgotPasswordInfo.userName ?: "",
                )
                .onSuccess {
                    updatePhonesState(DataState.Success, it)
                }
                .onFailure {
                    Log.d("MainClass","message = ${it.message}")
                    updatePhonesState(DataState.Error(it.message ?: "Something went wrong"), emptyList())
                }
        }
    }

    fun updatePhonesState(state: DataState, data: List<PhoneDetail>) {
        _forgotPassState.update { it.copy(phonesListState = state, phonesList = data) }
    }

}


data class ForgotPassState(
    val sendOtpDataState: DataState = DataState.Idle,

    val usernameDataState: DataState = DataState.Idle,
    val usernamesList: List<Username> = emptyList(),

    val phonesListState: DataState = DataState.Idle,
    val phonesList: List<PhoneDetail> = emptyList(),

    )