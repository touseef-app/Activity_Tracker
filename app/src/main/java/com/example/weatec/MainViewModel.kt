package com.example.weatec

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.use_case.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val preferencesRepository: PreferencesRepository
): ViewModel(){
    private val _scope: CoroutineScope = viewModelScope

    init {
        Log.d("MainViewModel", "MainViewModel init")
        preferencesRepository.getUserToken()
            .onEach { userToken ->
                AppState.userToken = userToken ?: ""
//                val viewState = when {
//                    userToken.isNullOrEmpty() -> MainViewState.LoggedOut
//                    AppState.shouldPresentDocumentRegistration -> MainViewState.DocumentsRegistration
//                    else -> MainViewState.LoggedIn
//                }
//                action(MainAction.SetViewState(viewState))
            }
            .launchIn(_scope)
    }

    fun printMe(){
        Log.d("MainViewModel", "Print me")
    }

    fun logOutUser() {
        viewModelScope.launch(Dispatchers.IO) {
            logoutUseCase.invoke()
                .collectLatest { logoutResult ->
                    when(logoutResult) {
                        is ApiResource.Error -> {
                            println("Logout -> Failed: ${logoutResult.data?.message}")
                        }
                        is ApiResource.Loading -> {
                            println("Logout -> Loading")
                        }
                        is ApiResource.Success -> {
                            val logOutResponse : String? = logoutResult.data?.message
                            println("Logout -> Success: $logOutResponse")
//                            signInResponse?.accessToken?.let { token ->
//                                println("Logged In -> Token received: $token")
////                                preferencesRepository.saveUserToken(token)
//                            }
                        }
                    }
                }
        }
    }



}