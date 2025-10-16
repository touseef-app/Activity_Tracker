package com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventDetailsUseCase
import com.weatec.weatecportalv3.features.usage_record.navigation.UsageRecordDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageRecordDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEventDetailsUseCase: GetEventDetailsUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(UsageRecordDetailsState())
    val dataState = _dataState.asStateFlow()

    init {
        val details = savedStateHandle.toRoute<UsageRecordDetails>()
        viewModelScope.launch {
            getDetails(details.id)
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getEventDetailsUseCase.invoke(id)
                .onSuccess {
                    setDetailsState(it)
                    _uiEvent.emit(DefaultUiEvent.Success)
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun setDetailsState(data: Event) {
        _dataState.update {
            it.copy( record = data)
        }
    }

}

data class UsageRecordDetailsState(

    val record: Event = Event(),

    )