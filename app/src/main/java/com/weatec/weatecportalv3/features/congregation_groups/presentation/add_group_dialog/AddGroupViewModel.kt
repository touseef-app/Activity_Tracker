package com.weatec.weatecportalv3.features.congregation_groups.presentation.add_group_dialog


import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.congregation_groups.data.api.CreateGroupRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.CreateGroupRequestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddGroupViewModel @Inject constructor(
    val createGroupRequestUseCase: CreateGroupRequestUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(false)

    var groupName = mutableStateOf<String>("")

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun createNewGroup() {

        if (groupName.value.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createGroupRequestUseCase.invoke(
                CreateGroupRequest(
                    name = groupName.value, activeYN = "Y", refGroupTypeCd = "CONGREGATION"
                )
            ).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Division created successfully"))
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}