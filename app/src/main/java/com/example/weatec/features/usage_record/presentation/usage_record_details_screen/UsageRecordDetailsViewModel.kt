package com.example.weatec.features.usage_record.presentation.usage_record_details_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.domain.use_case.GetEventCategoriesUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventDetailsUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventRulesUseCase
import com.example.weatec.features.usage_record.navigation.UsageRecordDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageRecordDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEventDetailsUseCase: GetEventDetailsUseCase,
    private val getEventCategoriesUseCase: GetEventCategoriesUseCase,
    private val getEventRulesUseCase: GetEventRulesUseCase
) : ViewModel() {

    private var _record = mutableStateOf(UsageRecord())
    val record = _record

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _eventCategories = mutableStateOf<List<EventCategory>>(emptyList())
    val eventCategories = _eventCategories

    private var _eventRules = mutableStateOf<List<EventRule>>(emptyList())
    val eventRules = _eventRules

    init {
        val details = savedStateHandle.toRoute<UsageRecordDetails>()
        viewModelScope.launch {
//            getDetails(details.id)
//            getCategories(details.id)
            getRules(details.id)
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getEventDetailsUseCase.invoke(id)
                .onSuccess {
                    _record.value = it
                    _uiEvent.emit(DefaultUiEvent.Success)
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun getCategories(id: Int) {
        viewModelScope.launch {
            getEventCategoriesUseCase.invoke(id)
                .onSuccess {
                    _eventCategories.value = it
                    _uiEvent.emit(DefaultUiEvent.Success)
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun getRules(id: Int) {
        viewModelScope.launch {
            getEventRulesUseCase.invoke(id)
                .onSuccess {
                    _eventRules.value = it
                    _uiEvent.emit(DefaultUiEvent.Success)
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }
}