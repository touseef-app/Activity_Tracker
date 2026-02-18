package com.weatec.weatecportalv3.features.my_account.presentation.user_devices_count

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.features.my_account.domain.use_case.GetUserDevicesCountUseCase
import com.weatec.weatecportalv3.features.my_account.domain.use_case.UpdateUserDevicesCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDevicesCountViewModel @Inject constructor(
    private val getUserDevicesCountUseCase: GetUserDevicesCountUseCase,
    private val updateUserDevicesCountUseCase: UpdateUserDevicesCountUseCase,
    ) : ViewModel() {

    val showLoader = mutableStateOf(true)
    val validateForm = mutableStateOf(false)
    val countValue = mutableStateOf("")

    private var _userDevicesCountState = MutableStateFlow(UserDevicesCountState())
    val userDevicesCountState = _userDevicesCountState.asStateFlow()

    init {
        getUserDevicesCount(
            AppState.currentUser.value?.userId ?: -1
        )
    }

    private fun getUserDevicesCount(userId: Int) {
        viewModelScope.launch {
            setDevicesCountState(DataState.Loading, null,null)
            getUserDevicesCountUseCase.invoke(
                userId
            ).onSuccess {
                setDevicesCountState(DataState.Success, it.count, it.billableDevicesCount, )
                countValue.value = it.billableDevicesCount?.toString() ?: ""
            }.onFailure { error ->
                setDevicesCountState(DataState.Error(error.message.toString()), null, null)
            }
        }
    }

    private fun setDevicesCountState(state: DataState, data: Int?, billableDevicesCount: Int?) {
        if (billableDevicesCount == null){
            _userDevicesCountState.update {
                it.copy(getState = state, count = data)
            }
        } else {
            _userDevicesCountState.update {
                it.copy(getState = state, count = data, billableDevicesCount = billableDevicesCount)
            }
        }
    }

    fun validateAndUpdate() {
        val count = countValue.value.toIntOrNull()

        if (count == null) {
            validateForm.value = true
            return
        }
        updateUserDevicesCount(
            userId = AppState.currentUser.value?.userId ?: -1,
            count = count
        )
    }

    private fun updateUserDevicesCount(userId: Int, count: Int) {
        viewModelScope.launch {
            setUpdateDevicesCountState(DataState.Loading)
            updateUserDevicesCountUseCase.invoke(
                userId = userId,
                count = count
            ).onSuccess {
                setDevicesCountState(DataState.Success, count, null)
                setUpdateDevicesCountState(DataState.SuccessWithMessage(it))
            }.onFailure { error ->
                setUpdateDevicesCountState(DataState.Error(error.message.toString()))
            }
        }
    }

    private fun setUpdateDevicesCountState(state: DataState) {
        _userDevicesCountState.update {
            it.copy(updateState = state)
        }
    }

}


data class UserDevicesCountState(

    val getState: DataState = DataState.Loading,
    val count: Int? = null,
    val billableDevicesCount: Int? = null,

    val updateState: DataState = DataState.Loading,

    )