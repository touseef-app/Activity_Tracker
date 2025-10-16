package com.weatec.weatecportalv3.features.settings.presentation.score_adjustment_flags.score_adjustment_flags_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentFlagsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ScoreAdjustmentFlagsListViewModel @Inject constructor(
    private val getScoreAdjustmentFlagsUseCase: GetScoreAdjustmentFlagsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _listData = mutableStateOf<List<ScoreAdjustmentFlag>>(emptyList())
    val listData: State<List<ScoreAdjustmentFlag>> = _listData

    init {
        getList()
    }

    fun getList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getScoreAdjustmentFlagsUseCase.invoke().onSuccess { result ->
                _listData.value = result
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}