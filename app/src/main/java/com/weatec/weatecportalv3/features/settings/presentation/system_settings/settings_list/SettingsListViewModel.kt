package com.weatec.weatecportalv3.features.settings.presentation.system_settings.settings_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.settings.data.ModuleSetting
import com.weatec.weatecportalv3.features.settings.data.SettingsListFilter
import com.weatec.weatecportalv3.features.settings.data.api.GetSettingsRequest
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetSettingsListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SettingsListViewModel @Inject constructor(
    private val getSettingsListUseCase: GetSettingsListUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _selectedFilters = mutableStateOf(SettingsListFilter())
    val selectedFilters = _selectedFilters

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _settings = mutableStateOf<List<ModuleSetting>>(emptyList())
    val settings: State<List<ModuleSetting>> = _settings

    init {
        getSettingsList(currentPage)
    }

    fun updateFilters(newFilters: SettingsListFilter) {
        _selectedFilters.value = newFilters
        _settings.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = SettingsListFilter()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            getSettingsList(currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getSettingsList(currentPage)
    }

    fun getSettingsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getSettingsListUseCase.invoke(
                GetSettingsRequest(
                    module = _selectedFilters.value.module,
                    type = _selectedFilters.value.type,
                    description = if (_selectedFilters.value.description != null) "like:" + _selectedFilters.value.description else null,
                    name = if (_selectedFilters.value.name != null) "like:" + _selectedFilters.value.name else null,
                    value = _selectedFilters.value.value,
                    page = page,
                )
            ).onSuccess { result ->
                _settings.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}