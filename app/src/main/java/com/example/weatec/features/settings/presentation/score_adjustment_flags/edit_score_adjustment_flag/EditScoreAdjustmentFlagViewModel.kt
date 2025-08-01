package com.example.weatec.features.settings.presentation.score_adjustment_flags.edit_score_adjustment_flag

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.settings.data.HeaderLink
import com.example.weatec.features.settings.data.ScoreAdjustmentFlag
import com.example.weatec.features.settings.domain.usecase.CreateHeaderLinkUseCase
import com.example.weatec.features.settings.domain.usecase.CreateScoreAdjustmentFlagUseCase
import com.example.weatec.features.settings.domain.usecase.DeleteScoreAdjustmentFlagUseCase
import com.example.weatec.features.settings.domain.usecase.GetHeaderLinkUseCase
import com.example.weatec.features.settings.domain.usecase.GetScoreAdjustmentFlagUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateHeaderLinkUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateScoreAdjustmentFlagUseCase
import com.example.weatec.features.settings.navigation.EditHeaderLinkDetails
import com.example.weatec.features.settings.navigation.EditScoreAdjustmentFlag
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditScoreAdjustmentFlagViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getScoreAdjustmentFlagUseCase: GetScoreAdjustmentFlagUseCase,
    private val updateScoreAdjustmentFlagUseCase: UpdateScoreAdjustmentFlagUseCase,
    private val createScoreAdjustmentFlagUseCase: CreateScoreAdjustmentFlagUseCase,
    private val deleteScoreAdjustmentFlagUseCase: DeleteScoreAdjustmentFlagUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var name = mutableStateOf<String?>(null)
    var score = mutableStateOf<String?>(null)

    private var _scoreFlag = mutableStateOf<ScoreAdjustmentFlag?>(null)
    val scoreFlag = _scoreFlag

    init {
        val id = savedStateHandle.toRoute<EditScoreAdjustmentFlag>().id
        if (id != null) {
            getDetails(id)
        }
    }

    private fun populate() {
        val scoreFlag = _scoreFlag.value
        if (scoreFlag != null) {
            name.value = scoreFlag.flagName ?: ""
            score.value = scoreFlag.flagScoreNr ?: ""
        }
    }

    private fun getDetails(type: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getScoreAdjustmentFlagUseCase.invoke(type).onSuccess {
                _scoreFlag.value = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (
            (name.value == null || name.value?.isEmpty() == true) ||
            (score.value == null || score.value?.isEmpty() == true)
        ) {
            return
        }
        val scoreFlag = _scoreFlag.value

        if (scoreFlag?.flagId != null) {
            updateRule(
                scoreFlag.copy(
                    flagName = name.value,
                    flagScoreNr = score.value,
                )
            )
        } else {
            createHeaderLink(
                ScoreAdjustmentFlag(
                    flagName = name.value,
                    flagScoreNr = score.value,
                    activeYN = "Y",
                    _method = null
                )
            )
        }
    }

    private fun createHeaderLink(scoreFlag: ScoreAdjustmentFlag) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createScoreAdjustmentFlagUseCase.invoke(scoreFlag).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Score Flag created successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun updateRule(scoreFlag: ScoreAdjustmentFlag) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateScoreAdjustmentFlagUseCase.invoke(
                scoreFlag
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Score Flag updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun deleteFlag() {
        val scoreFlag = _scoreFlag.value
        if (scoreFlag != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                deleteScoreAdjustmentFlagUseCase.invoke(scoreFlag.flagId ?: 0).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted("Score Flag deleted successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

}