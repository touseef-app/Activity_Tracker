package com.example.weatec.core.data


/**
 * Created by Touseef Zia on 13/05/2025
 */
sealed class DataState {
    data object Idle : DataState()
    data object Loading : DataState()
    data object Success : DataState()
    data class SuccessWithMessage(val message: String) : DataState()
    data object NoDataFound : DataState()
    data class Error(val message: String) : DataState()
}