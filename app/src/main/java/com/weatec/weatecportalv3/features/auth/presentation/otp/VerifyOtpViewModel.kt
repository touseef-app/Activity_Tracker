package com.weatec.weatecportalv3.features.auth.presentation.otp

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.OtpValidator
import com.weatec.weatecportalv3.features.auth.domain.ForgotPasswordInfo
import com.weatec.weatecportalv3.features.auth.domain.use_case.ForgotPasswordUseCase
import com.weatec.weatecportalv3.features.auth.domain.use_case.VerifyOtpUseCase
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
    var showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)
    val otpValue = mutableStateOf("")

    private var _verifyOtpState = MutableStateFlow(VerifyOtpState())
    val verifyOtpState = _verifyOtpState.asStateFlow()
    var forgotPasswordInfo : ForgotPasswordInfo = ForgotPasswordInfo()
/*    private var timerJob: Job? = null

    // Countdown timer values
    var timerSeconds = mutableIntStateOf(30)
    var isTimerRunning = mutableStateOf(true)


    init {
        startTimer()
    }

    fun startTimer() {
        timerJob?.cancel()
        isTimerRunning.value = true
        timerSeconds.intValue = 30

        timerJob = viewModelScope.launch {
            while (timerSeconds.intValue > 0) {
                delay(1000)
                timerSeconds.intValue -= 1
            }
            isTimerRunning.value = false
        }
    }*/


    fun verifyOtp() {
        validateForm.value = true
        if (OtpValidator().validate(otpValue.value).isValid){
            updateOtpState(DataState.Loading)
            viewModelScope.launch {
                verifyOtpUseCase.invoke( username = forgotPasswordInfo.userName ?: "", otp = otpValue.value )
                    .onSuccess {
                        updateOtpState(DataState.SuccessWithMessage(it))
                    }
                    .onFailure {
                        updateOtpState(DataState.Error(it.message ?: "Something went wrong"))
                    }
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
                username = forgotPasswordInfo.userName ?: "",
                phone = forgotPasswordInfo.phone?.phoneKey ?: "",
                email = forgotPasswordInfo.email,
                resendToken = true
            )
                .onSuccess {
                    updateReSendOtpState(DataState.SuccessWithMessage(it))
//                    startTimer()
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