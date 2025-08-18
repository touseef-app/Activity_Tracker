package com.example.weatec.features.scoring_dashboard.presentation.scoring_dashboard

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.weatec.core.data.DefaultUiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject


@HiltViewModel
class ScoringDashboardViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val showLoader = mutableStateOf(false)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

//    private var _dataState = MutableStateFlow(CongregationDataState())
//    val dataState = _dataState.asStateFlow()


    init {

    }


}