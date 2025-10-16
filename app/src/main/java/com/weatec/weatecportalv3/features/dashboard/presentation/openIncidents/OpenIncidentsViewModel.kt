package com.weatec.weatecportalv3.features.dashboard.presentation.openIncidents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.dashboard.data.api.OpenIncident
import com.weatec.weatecportalv3.features.dashboard.domain.use_case.GetOpenIncidentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpenIncidentsViewModel @Inject constructor(
    private val getOpenIncidentsUseCase: GetOpenIncidentsUseCase,
): ViewModel() {

    private var _openIncidentsState = MutableStateFlow(OpenIncidentsState())
    val openIncidentsState = _openIncidentsState.asStateFlow()

    init {
        getOpenIncidents()
    }

    private fun updateOpenIncidentsState(state: DataState, data: List<OpenIncident>) {
        _openIncidentsState.update {
            it.copy(openIncidentsUiState = state, openIncidentsList = data)
        }
    }

    private fun getOpenIncidents() {
        viewModelScope.launch {
            updateOpenIncidentsState(DataState.Loading, emptyList())
            getOpenIncidentsUseCase.invoke()
                .onSuccess { result ->
                    updateOpenIncidentsState(DataState.Success, result)
                }
                .onFailure { error ->
                    updateOpenIncidentsState(DataState.Error(error.message ?: ""), emptyList())
                }

        }
    }
}


data class OpenIncidentsState(
    val openIncidentsUiState: DataState = DataState.Loading,
    val openIncidentsList: List<OpenIncident> = emptyList(),
)