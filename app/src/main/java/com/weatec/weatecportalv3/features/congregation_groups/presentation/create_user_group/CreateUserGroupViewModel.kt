package com.weatec.weatecportalv3.features.congregation_groups.presentation.create_user_group

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CreateGroupRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.CreateGroupRequestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateUserGroupViewModel @Inject constructor(
    private val createGroupRequestUseCase: CreateGroupRequestUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var name = mutableStateOf<String?>(null)


    fun onSave() {
        if (
            (name.value == null || name.value?.isEmpty() == true)
        ) {
            return
        }
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createGroupRequestUseCase.invoke(
                CreateGroupRequest(
                    name = name.value, activeYN = "Y", refGroupTypeCd = "CONGREGATION"
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Group created successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

}