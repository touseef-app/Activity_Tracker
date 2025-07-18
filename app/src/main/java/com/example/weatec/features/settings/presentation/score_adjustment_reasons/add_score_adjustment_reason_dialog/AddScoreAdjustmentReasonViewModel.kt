package com.example.weatec.features.settings.presentation.score_adjustment_reasons.add_score_adjustment_reason_dialog


import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.congregation_groups.data.api.CreateGroupRequest
import com.example.weatec.features.congregation_groups.domain.use_case.CreateGroupRequestUseCase
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.usecase.CreateScoreAdjustmentReasonUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddScoreAdjustmentReasonViewModel @Inject constructor(
    val createScoreAdjustmentReasonUseCase: CreateScoreAdjustmentReasonUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(false)

    var reasonName = mutableStateOf<String>("")

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun createNewGroup() {

        if (reasonName.value.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createScoreAdjustmentReasonUseCase.invoke(
                ScoreAdjustmentReason(
                    reasonName = reasonName.value, activeYN = "Y",
                    _method = null
                )
            ).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Reason created successfully"))
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}