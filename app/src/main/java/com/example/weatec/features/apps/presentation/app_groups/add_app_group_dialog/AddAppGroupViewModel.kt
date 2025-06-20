package com.example.weatec.features.apps.presentation.app_groups.add_app_group_dialog

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.domain.usecase.CreateAppGroupUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGroupsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddAppGroupViewModel @Inject constructor(
    val createAppGroupUseCase: CreateAppGroupUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(false)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun createNewAppGroup(name: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createAppGroupUseCase.invoke(
                CreateAppGroupRequest(name)
            ).onSuccess { result ->
                onSuccess()
            _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}