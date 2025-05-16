package com.example.weatec.core.data

sealed class DefaultUiEvent {
    data object Loading : DefaultUiEvent()
    data object Success : DefaultUiEvent()
    data class Error(val message: String) : DefaultUiEvent()
}