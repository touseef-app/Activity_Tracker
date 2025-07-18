package com.example.weatec.features.settings.presentation.score_adjustment_reasons.edit_score_adjustment_reason

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.usecase.DeleteScoreAdjustmentReasonUseCase
import com.example.weatec.features.settings.domain.usecase.GetScoreAdjustmentReasonUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateScoreAdjustmentReasonUseCase
import com.example.weatec.features.settings.navigation.EditScoreAdjustmentReason
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditScoreAdjustmentReasonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getScoreAdjustmentReasonUseCase: GetScoreAdjustmentReasonUseCase,
    private val updateScoreAdjustmentReasonUseCase: UpdateScoreAdjustmentReasonUseCase,
    private val deleteScoreAdjustmentReasonUseCase: DeleteScoreAdjustmentReasonUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var reasonName = mutableStateOf<String?>(null)
    var showDeleteDialog = mutableStateOf(false)

    private var reason: ScoreAdjustmentReason? = null

    init {
        val reasonId: Int = savedStateHandle.toRoute<EditScoreAdjustmentReason>().reasonId
        getReason(reasonId)
    }

    private fun populate() {
        if (reason != null) {
            reasonName.value = reason?.reasonName ?: ""
        }
    }

    private fun getReason(reasonId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getScoreAdjustmentReasonUseCase.invoke(reasonId).onSuccess {
                reason = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (reason != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateScoreAdjustmentReasonUseCase.invoke(
                    reason!!.copy(
                        reasonName = reasonName.value,
                    )
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Score Update Reason updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

    fun onDelete() {
        if (reason != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                deleteScoreAdjustmentReasonUseCase.invoke(
                    reason!!.reasonId ?: 0
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted("Score Update Reason deleted successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

}