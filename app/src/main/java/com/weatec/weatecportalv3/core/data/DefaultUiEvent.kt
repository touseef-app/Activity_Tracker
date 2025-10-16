package com.weatec.weatecportalv3.core.data

interface UiEvent

sealed class DefaultUiEvent: UiEvent {
    data object Loading : DefaultUiEvent()
    data object Success : DefaultUiEvent()
    data class Error(val message: String) : DefaultUiEvent()
    data class SuccessWithMessage(val message: String) : DefaultUiEvent()
    data class RecordDeleted(val message: String) : DefaultUiEvent()
}