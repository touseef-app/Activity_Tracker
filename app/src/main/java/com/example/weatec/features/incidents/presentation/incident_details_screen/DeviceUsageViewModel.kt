package com.example.weatec.features.incidents.presentation.incident_details_screen

import android.R.id.input
import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.formatDate
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.api.GetUserGroupsRequest
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.incidents.domain.use_case.GetIncidentCommentsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentDetailsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentUserContactsUseCase
import com.example.weatec.features.incidents.domain.use_case.UpdateIncidentUseCase
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.api.GetEventsRequest
import com.example.weatec.features.usage_record.domain.use_case.GetEventCategoriesUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventLogsUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventRulesUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import com.example.weatec.features.usage_record.presentation.components.UsageRecordInfoState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.apache.poi.hssf.usermodel.HeaderFooter.date
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.collections.plus


@HiltViewModel
class DeviceUsageViewModel @Inject constructor(
    private val getFilteredEventsUseCase: GetFilteredEventsUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _events = mutableStateOf<List<Event>>(emptyList())
    val events: State<List<Event>> = _events

    var deviceId: String? = null
    var eventDate: String? = null

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getEventsList(currentPage + 1)
        }
    }

    fun resetList() {
        _events.value = emptyList()
        currentPage = 1
        totalPages = 1
        getEventsList(currentPage)
    }

    fun getEventsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)

            var startDate = ""
            var endDate = ""
            if (eventDate != null) {
                val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val originalDate = format.parse(eventDate)!!

                // Step 1: Subtract 5 hour
                val cal = Calendar.getInstance()
                cal.time = originalDate
                cal.add(Calendar.HOUR_OF_DAY, -5)
                val minusOneHour = cal.time

                // Step 2: +10 minutes
                val calPlus10 = Calendar.getInstance()
                calPlus10.time = minusOneHour
                calPlus10.add(Calendar.MINUTE, 10)
                val plus10Minutes = calPlus10.time

                // Step 3: -10 minutes
                val calMinus10 = Calendar.getInstance()
                calMinus10.time = minusOneHour
                calMinus10.add(Calendar.MINUTE, -10)
                val minus10Minutes = calMinus10.time

                startDate = format.format(minus10Minutes)
                endDate = format.format(plus10Minutes)

                println("Original:      ${format.format(originalDate)}")
                println("-1 Hour:       ${format.format(minusOneHour)}")
                println("-1H +10Min:    ${format.format(plus10Minutes)}")
                println("-1H -10Min:    ${format.format(minus10Minutes)}")
            }

            getFilteredEventsUseCase.invoke(
                GetEventsRequest(
                    eventDeviceId = deviceId,
                    date = ">=::${startDate}||<=::${endDate}",
                    select = "event_dt,device_internal_id,event_id,url_tx,title_tx,app_title_tx,extra,type_cd,score_nr,users.name_tx as user_name_tx,events.creat_dt",
                    currentPage = page
                )
            ).onSuccess { result ->
                _events.value = _events.value + (result.data ?: emptyList())
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}