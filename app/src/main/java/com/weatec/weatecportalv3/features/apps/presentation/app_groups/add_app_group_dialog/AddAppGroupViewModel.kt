package com.weatec.weatecportalv3.features.apps.presentation.app_groups.add_app_group_dialog

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.CreateAppGroupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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