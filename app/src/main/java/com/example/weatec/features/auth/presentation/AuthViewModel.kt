package com.example.weatec.features.auth.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private var _loginUiState: MutableStateFlow<LoginUiEvent> = MutableStateFlow(LoginUiEvent.Idle)
    var loginUiState: StateFlow<LoginUiEvent> = _loginUiState.asStateFlow()


    init {
        Log.d("ViewModel", "AuthViewModel init")
    }

    fun updateLoginUiState(event: LoginUiEvent = LoginUiEvent.Idle){
        _loginUiState.value = event
    }

    fun signInUser() {
        viewModelScope.launch(Dispatchers.IO) {
            signInUseCase.invoke(signInInfo = SignInInfo(usernameTx = "admin", hashTx = "Ftp878Vt"))
                .collectLatest { signInResult ->
                    when(signInResult) {
                        is ApiResource.Error -> {
                            updateLoginUiState(LoginUiEvent.ShowError(errorMessage = signInResult.message ?: signInResult.data?.message ?: "Login Failed"))
                            println("signInUser -> Failed: ${signInResult.data?.message} ${signInResult.message}")
                        }
                        is ApiResource.Loading -> {
                            updateLoginUiState(LoginUiEvent.LoadingState)
                            println("signInUser -> Loading")
                        }
                        is ApiResource.Success -> {
                            val signInResponse : SignInResponse? = signInResult.data?.data
                            println("signInUser -> Success: ${signInResult.data?.data?.user?.userName}")
                            signInResponse?.accessToken?.let { token ->
                            println("signInUser -> Token received: $token")
                                preferencesRepository.saveUserToken(token)
                                updateLoginUiState(LoginUiEvent.LoggedInSuccessfully)
                            }
                        }
                    }
                }
        }
    }



    sealed class LoginUiEvent {
        data class ShowError(val errorMessage: String) : LoginUiEvent()
        data object LoggedInSuccessfully : LoginUiEvent()
        data object LoadingState : LoginUiEvent()
        data object Idle : LoginUiEvent()
    }

}