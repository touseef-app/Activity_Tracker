package com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen

import android.icu.text.SimpleDateFormat
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsRequest
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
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
//    var totalPages: Int = 1
    var hasNext = false

    private var _events = mutableStateOf<List<Event>>(emptyList())
    val events: State<List<Event>> = _events

    var deviceId: String? = null
    var eventDate: String? = null

    fun loadNextPage() {
        if (/*currentPage < totalPages*/ hasNext && !showLoader.value) {
            getEventsList(currentPage + 1)
        }
    }

    fun resetList() {
        _events.value = emptyList()
        currentPage = 1
//        totalPages = 1
        hasNext = false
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
//                totalPages = result.totalPages
                hasNext = result.nextPageUrl != null
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}