package com.example.weatec.features.auth.presentation.otp

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.features.auth.domain.use_case.ForgotPasswordUseCase
import com.example.weatec.features.auth.domain.use_case.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyOtpViewModel @Inject constructor(
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val forgotPasswordUseCase: ForgotPasswordUseCase
    ) : ViewModel() {
        init { }
    var showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)
    val otp = mutableStateOf("")

    private var _verifyOtpState = MutableStateFlow(VerifyOtpState())
    val verifyOtpState = _verifyOtpState.asStateFlow()
    var forgotPasswordInfo : ForgotPasswordInfo = ForgotPasswordInfo()

    fun validateForm(){
        validateForm.value = true
        verifyOto()
    }
    private fun verifyOto() {
    updateOtpState(DataState.Loading)
        viewModelScope.launch {
            verifyOtpUseCase.invoke( username = "", otp = otp.value )
                .onSuccess {
                    updateOtpState(DataState.Success)
                }
                .onFailure {
                    updateOtpState(DataState.Error(it.message ?: "Something went wrong"))
                }
        }
    }

    private fun updateOtpState(state: DataState) {
        _verifyOtpState.update { it.copy( dataState = state) }
    }

    fun resendOtp() {
        updateReSendOtpState(DataState.Loading)
        viewModelScope.launch {
            forgotPasswordUseCase.invoke(
                username = forgotPasswordInfo.userName,
                phone = forgotPasswordInfo.phone ?: "",
                email = forgotPasswordInfo.email,
                resendToken = true
            )
                .onSuccess {
                    updateReSendOtpState(DataState.Success)
                }
                .onFailure {
                    updateReSendOtpState(DataState.Error(it.message ?: "Something went wrong"))
                }
        }
    }

    private fun updateReSendOtpState(state: DataState) {
        _verifyOtpState.update { it.copy(reSendOtpDataState = state) }
    }

}

data class VerifyOtpState(
    val dataState: DataState = DataState.Idle,

    val reSendOtpDataState: DataState = DataState.Idle,

    )