package com.example.weatec.features.settings.presentation.score_adjustment_reasons.adjustment_reasons_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.data.ScoreAdjustmentReason
import com.example.weatec.features.settings.domain.usecase.GetCategoryLevelsUseCase
import com.example.weatec.features.settings.data.SettingsListFilter
import com.example.weatec.features.settings.domain.usecase.GetScoreAdjustmentReasonsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class ScoreAdjustmentReasonsListViewModel @Inject constructor(
    private val getScoreAdjustmentReasonsUseCase: GetScoreAdjustmentReasonsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _listData = mutableStateOf<List<ScoreAdjustmentReason>>(emptyList())
    val listData: State<List<ScoreAdjustmentReason>> = _listData

    var showAddDialog = mutableStateOf(false)

    init {
        getList()
    }

    fun getList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getScoreAdjustmentReasonsUseCase.invoke().onSuccess { result ->
                _listData.value = result
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}