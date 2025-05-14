package com.example.weatec.features.dashboard.presentation.dashboard

import android.content.Context
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.features.dashboard.data.api.StatusWiseIncident
import com.example.weatec.features.dashboard.domain.use_case.GetIncidentStatusWiseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getIncidentStatusWiseUseCase: GetIncidentStatusWiseUseCase,
): ViewModel() {

//    private var _incidentStatusWiseState: MutableSharedFlow<LoginUiEvent> = MutableSharedFlow()
//    var incidentStatusWiseState: SharedFlow<LoginUiEvent> = _incidentStatusWiseState
    private var _dashboardState = MutableStateFlow(DashboardState())
    val dashboardState = _dashboardState.asStateFlow()

    init {
        Log.d("ViewModel", "DashboardViewModel init")

    }

    var userSearchQuery = mutableStateOf("")

    var incidentReportOption = mutableStateOf("")

    private val _incidentReportOptions = mutableStateOf<List<String>>(
        listOf("Option A","Option B", "Option C")
    )
    val incidentReportOptions: State<List<String>> = _incidentReportOptions

    private val _userComments = mutableStateOf<List<String>>(
       listOf(
           "asdd",
           "asddasd  d d",
           "asddadsd"
       )
    )
    val userComments: State<List<String>> = _userComments

    fun onSearchClick() {

    }

    fun onViewReportClick() {

    }

    private fun updateStatusWiseIncidentState(state: String, data: StatusWiseIncident?) {
        _dashboardState.update {
            it.copy(statusWiseIncidentState = state, statusWiseIncidents = data)
        }
    }

    fun getIncidentStatusWise() {
        updateStatusWiseIncidentState(DataState.STATE_LOADING, null)
        viewModelScope.launch(Dispatchers.IO) {
            getIncidentStatusWiseUseCase.invoke()
                .onSuccess {
                    updateStatusWiseIncidentState(DataState.STATE_COMPLETED, it.first())
                }
                .onFailure {
                    updateStatusWiseIncidentState(DataState.STATE_ERROR, null)
                }
                /*.collectLatest { result ->
                    when(result) {
                        is ApiResource.Loading -> {
                            Log.e("MainClass","getIncidentStatusWiseUseCase Loading")

                        }
                        is ApiResource.Error -> {
                            Log.e("MainClass","getIncidentStatusWiseUseCase Error")

                        }
                        is ApiResource.Success -> {
                            Log.e("MainClass","getIncidentStatusWiseUseCase Success")
                            val data: List<StatusWiseIncident>? = result.data?.data
                            val state: String = if(data.isNullOrEmpty()){
                                DataState.STATE_NO_DATA_FOUND
                            }else{
                                DataState.STATE_COMPLETED
                            }
                            updateStatusWiseIncidentState(state = state, data = data?.first())

                        }
                    }
                }*/
        }
    }

}

data class DashboardState(
    val statusWiseIncidentState: String = DataState.STATE_LOADING,
    val statusWiseIncidents: StatusWiseIncident? = null,
)