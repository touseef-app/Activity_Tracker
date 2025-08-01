package com.example.weatec.features.settings.presentation.contact_types.contact_types_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.settings.data.ContactType
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.domain.usecase.GetContactTypesUseCase
import com.example.weatec.features.settings.domain.usecase.GetRefLevelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ContactTypesListViewModel @Inject constructor(
    private val getContactTypesUseCase: GetContactTypesUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _listData = mutableStateOf<List<ContactType>>(emptyList())
    val listData: State<List<ContactType>> = _listData

    init {
        getList()
    }

    fun getList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getContactTypesUseCase.invoke().onSuccess { result ->
                _listData.value = result
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}