package com.weatec.weatecportalv3.features.scoring_dashboard.presentation.scoring_dashboard

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.core.presentation.BarChartData
import com.weatec.weatecportalv3.core.presentation.PointData
import com.weatec.weatecportalv3.core.utils.getCurrentDate
import com.weatec.weatecportalv3.core.utils.getDateDaysAgo
import com.weatec.weatecportalv3.features.devices.domain.use_case.GetDeviceSourcesUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.data.DateWiseStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardHorizonStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UpdateSyncTimeRequest
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UptimeInfo
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetDateWiseStatsUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetHorizonStatsUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetTimeStatsUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.GetUptimeUseCase
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case.UpdateSyncTimeUseCase
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters.Companion.DATE_FORMAT
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
class ScoringDashboardViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val getDeviceSourcesUseCase: GetDeviceSourcesUseCase,
    private val getTimeStatsUseCase: GetTimeStatsUseCase,
    private val getUptimeUseCase: GetUptimeUseCase,
    private val getDateWiseStatsUseCase: GetDateWiseStatsUseCase,
    private val getHorizonStatsUseCase: GetHorizonStatsUseCase,
    private val updateSyncTimeUseCase: UpdateSyncTimeUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(ScoringDashboardState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()
    var showTimeDialog = mutableStateOf(false)
    var startDate = mutableStateOf(getDateDaysAgo(5, DATE_FORMAT))
    var endDate = mutableStateOf(getCurrentDate(DATE_FORMAT))
    var selectedSource = mutableStateOf<DropdownItem?>(DropdownItem("All", value = "All"))

    init {
        getDeviceSources()
        loadData()
    }

    fun loadData() {
        getTimeStats()
        getUptime()
        getDateWiseStats()
        getHorizonStats()
    }

    /*
    private fun getChartData(dateWiseState: DateWiseStats): List<BarChartData> {

        val receivedEvents: MutableList<PointData> = mutableListOf()
        val scoredEvents: MutableList<PointData> = mutableListOf()
        val failedEvents: MutableList<PointData> = mutableListOf()
        val ignoredEvents: MutableList<PointData> = mutableListOf()

        val map = dateWiseState.stats
//        val dates = map?.keys?.sorted()?.drop(1)
        val dates = getDatesBetween(startDate.value, endDate.value)
        val result = dates.toMutableList()
        while (result.size < 4) {
            result.add("")
        }

        result.forEach { it ->
            val data = map?.get(it)
            receivedEvents.add(
                PointData(
                    xLabel = it, yValue = data?.totalEventsFetched?.toFloat()
                        ?: 0.0f
                )
            )
            scoredEvents.add(
                PointData(
                    xLabel = it, yValue = data?.totalInsertedEvents?.toFloat()
                        ?: 0.0f
                )
            )
            failedEvents.add(
                PointData(
                    xLabel = it, yValue = data?.failedEvents?.toFloat()
                        ?: 0.0f
                )
            )
            ignoredEvents.add(
                PointData(
                    xLabel = it, yValue = data?.ignoredEvents?.toFloat()
                        ?: 0.0f
                )
            )
        }

        val data = listOf(
            BarChartData(
                "Received Events",
                data = receivedEvents,
                color = Color(0xff00cfe8),
                infoTitle = "Received"
            ),
            BarChartData(
                "Scored Events",
                data = scoredEvents,
                color = Color(0xff28c76f),
                infoTitle = "Scored"
            ),
            BarChartData(
                "Failed Events",
                data = failedEvents,
                color = Color(0xffe94646),
                infoTitle = "Failed"
            ),
            BarChartData(
                "Ignored Events",
                data = ignoredEvents,
                color = Color(0xff9c27b0),
                infoTitle = "Ignored"
            ),
        )

        return data
    }
    */
    private fun getChartData(dateWiseState: DateWiseStats): List<BarChartData> {

        val receivedEvents = mutableListOf<PointData>()
        val scoredEvents = mutableListOf<PointData>()
        val failedEvents = mutableListOf<PointData>()
        val ignoredEvents = mutableListOf<PointData>()

        // Sort API data by date
        val sortedList = dateWiseState.stats
            .filter { !it.date.isNullOrEmpty() }
            .sortedBy { it.date }

        sortedList.forEach { data ->

            val date = data.date ?: ""

            receivedEvents.add(
                PointData(
                    xLabel = date,
                    yValue = data.totalEventsFetched?.toFloat() ?: 0f
                )
            )

            scoredEvents.add(
                PointData(
                    xLabel = date,
                    yValue = data.totalInsertedEvents?.toFloat() ?: 0f
                )
            )

            failedEvents.add(
                PointData(
                    xLabel = date,
                    yValue = data.failedEvents?.toFloat() ?: 0f
                )
            )

            ignoredEvents.add(
                PointData(
                    xLabel = date,
                    yValue = data.ignoredEvents?.toFloat() ?: 0f
                )
            )
        }

        return listOf(
            BarChartData(
                "Received Events",
                data = receivedEvents,
                color = Color(0xff00cfe8),
                infoTitle = "Received"
            ),
            BarChartData(
                "Scored Events",
                data = scoredEvents,
                color = Color(0xff28c76f),
                infoTitle = "Scored"
            ),
            BarChartData(
                "Failed Events",
                data = failedEvents,
                color = Color(0xffe94646),
                infoTitle = "Failed"
            ),
            BarChartData(
                "Ignored Events",
                data = ignoredEvents,
                color = Color(0xff9c27b0),
                infoTitle = "Ignored"
            )
        )
    }

    fun updateSyncTime(dateTime: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateSyncTimeUseCase.invoke(
                UpdateSyncTimeRequest(
                    dateTime,
                    timezone = TimeZone.getDefault().id
                )
            ).onSuccess {
                loadData()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    private fun getDeviceSources() {
        viewModelScope.launch {
            setSourcesState(DataState.Loading, emptyList())
            getDeviceSourcesUseCase.invoke().onSuccess {
                setSourcesState(DataState.Success, listOf(DropdownItem("All", value = "All")) + it)
            }.onFailure {
                setSourcesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun getTimeStats() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getTimeStatsUseCase.invoke(TimeZone.getDefault().id).onSuccess {
                setTimeStatsState(it)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    private fun getUptime() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUptimeUseCase.invoke().onSuccess {
                setUptimeState(it)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    fun getDateWiseStats() {
        if (startDate.value > endDate.value) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Error("End date must be greater than start date"))
            }
            return
        }
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getDateWiseStatsUseCase.invoke(TimeZone.getDefault().id, startDate.value, endDate.value)
                .onSuccess {
                    setDateWiseStatsState(getChartData(it))
                    _uiEvent.emit(DefaultUiEvent.Success)
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
                }
        }
    }

    fun getHorizonStats() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getHorizonStatsUseCase.invoke()
                .onSuccess {
                    setHorizonStateState(it)
                    _uiEvent.emit(DefaultUiEvent.Success)
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
                }
        }
    }

    private suspend fun setSourcesState(state: DataState, data: List<DropdownItem>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(sourcesState = state, sourcesList = data)
            }
        }
    }

    private suspend fun setUptimeState(data: UptimeInfo) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(uptimeInfo = data)
            }
        }
    }

    private suspend fun setTimeStatsState(data: ScoringDashboardStats) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(stats = data)
            }
        }
    }

    private suspend fun setDateWiseStatsState(data: List<BarChartData>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(chartData = data)
            }
        }
    }

    private suspend fun setHorizonStateState(data: ScoringDashboardHorizonStats?) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(horizonStats = data)
            }
        }
    }

}

data class ScoringDashboardState(

    val sourcesState: DataState = DataState.Loading,
    val sourcesList: List<DropdownItem> = emptyList(),
    val stats: ScoringDashboardStats = ScoringDashboardStats(),
    val uptimeInfo: UptimeInfo = UptimeInfo(),

    val chartData: List<BarChartData>? = null,
    val horizonStats: ScoringDashboardHorizonStats? = null


)