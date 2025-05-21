package com.example.weatec.features.auth.presentation

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.R
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.features.auth.data.api.SignInInfo
import com.example.weatec.features.auth.data.api.SignInResponse
import com.example.weatec.features.auth.domain.use_case.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private var _loginUiState: MutableSharedFlow<LoginUiEvent> = MutableSharedFlow()
    var loginUiState: SharedFlow<LoginUiEvent> = _loginUiState

    var userName =  mutableStateOf("")

    init {
        Log.d("ViewModel", "AuthViewModel init")
    }

    private fun updateLoginUiState(event: LoginUiEvent = LoginUiEvent.Idle){
        viewModelScope.launch {
            _loginUiState.emit(event)
        }
    }

    fun signInUser(context: Context, userName: String?, pass: String?) {
        updateLoginUiState(LoginUiEvent.LoadingState)
        if(validateLoginForm(context = context, userName = userName, password = pass)){
            viewModelScope.launch(Dispatchers.IO) {

                signInUseCase.invoke(signInInfo = SignInInfo(usernameTx = userName, hashTx = pass))
                    .onSuccess {
                        updateLoginUiState(LoginUiEvent.LoggedInSuccessfully)
                    }.onFailure {

                        updateLoginUiState(LoginUiEvent.ShowError(errorMessage = it.message ?: "Login Failed"))
                    }


                    /*.collectLatest { signInResult ->

                        signInResult.onSuccess {

                        }.onFailure {

                        }
                         //false
                        when(signInResult) {
                            is ApiResource.Error -> {
                                updateLoginUiState(LoginUiEvent.ShowError(errorMessage = signInResult.message ?: signInResult.data?.message ?: "Login Failed"))
                            }
                            is ApiResource.Loading -> {
                                updateLoginUiState(LoginUiEvent.LoadingState)
                            }
                            is ApiResource.Success -> {
                                val signInResponse : SignInResponse = signInResult.data.data
                                signInResponse.accessToken?.let { token ->
                                    println("signInUser -> Token received: $token")
                                    preferencesRepository.saveUserToken(token)
                                    updateLoginUiState(LoginUiEvent.LoggedInSuccessfully)
                                }
                            }
                        }
                    }*/
            }
        }
    }

    private fun validateLoginForm(context: Context, userName: String?, password: String?): Boolean{
        val ids = ArrayList<Int>()

        if (userName.isNullOrEmpty()){
            ids.add(R.string.fill_username_message)
        }
        if (password.isNullOrEmpty()){
            ids.add(R.string.fill_password_message)
        }
        if (ids.isNotEmpty()){
            var message = ""
            ids.forEachIndexed { index, i ->
                message += context.getString(i)
                message += "\n"
            }
            updateLoginUiState(LoginUiEvent.ShowValidationDialog(validationMessage = message))
            return false
        }else{
            return true
        }
    }

}
sealed class LoginUiEvent {
    data class ShowError(val errorMessage: String) : LoginUiEvent()
    data class ShowValidationDialog(val validationMessage: String) : LoginUiEvent()
    data object LoggedInSuccessfully : LoginUiEvent()
    data object LoadingState : LoginUiEvent()
    data object Idle : LoginUiEvent()
}