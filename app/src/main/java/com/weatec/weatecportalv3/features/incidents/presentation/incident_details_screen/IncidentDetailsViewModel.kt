package com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.features.users.data.UserType
import kotlinx.coroutines.CancellationException
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.utils.UrlValidator
import com.weatec.weatecportalv3.core.utils.getEventDateRange
import com.weatec.weatecportalv3.features.apps.domain.usecase.GenerateAppImageUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppScrapeDataUseCase
import com.weatec.weatecportalv3.features.apps.presentation.components.CategorizationInfoCardViewModel
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.CommonDataState
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentApp
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.data.api.CombineIncidentsRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.CombineIncidentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentAppUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentCommentsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentDetailsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentUserContactsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsToCombineUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdateIncidentUseCase
import com.weatec.weatecportalv3.features.incidents.navigation.DeepLinkIncidentDetails
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentDetails
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters.Companion.DATE_FORMAT
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsRequest
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class IncidentDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getIncidentDetailsUseCase: GetIncidentDetailsUseCase,
    private val getFilteredEventsUseCase: GetFilteredEventsUseCase,
    private val getIncidentCommentsUseCase: GetIncidentCommentsUseCase,
    private val getIncidentUserContactsUseCase: GetIncidentUserContactsUseCase,
    private val updateIncidentUseCase: UpdateIncidentUseCase,
    private val getIncidentsToCombineUseCase: GetIncidentsToCombineUseCase,
    private val combineIncidentsUseCase: CombineIncidentsUseCase,
    private val getIncidentAppUseCase: GetIncidentAppUseCase,
    private val generateAppImageUseCase: GenerateAppImageUseCase,
    private val getAppScrapeDataUseCase: GetAppScrapeDataUseCase,
) : ViewModel() {

    var categorizationInfoCardViewModel = CategorizationInfoCardViewModel()

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(IncidentDetailsState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()
    var incidentNotFound = mutableStateOf(false)

    //    var bitmap = mutableStateOf<Bitmap?>(null)
    var bitmapTitle = mutableStateOf<String?>(null)
    var bitmapDescription = mutableStateOf<String?>(null)
    var selectedContactRecipients = mutableStateListOf<Int?>()
    var includeAttachment = mutableStateOf(false)
    var newComment = mutableStateOf<String>("")

    private var _userId: Int? = null
    val userId: Int?
        get() = _userId

    private var _fromCommentId: Int? = null
    val fromCommentId: Int?
        get() = _fromCommentId

    init {
        var id: Int
        val incidentDetails = runCatching { savedStateHandle.toRoute<IncidentDetails>() }.getOrNull()
        if (incidentDetails != null) {
            _userId = incidentDetails.userId
            _fromCommentId = incidentDetails.commentId
            id = incidentDetails.id
        } else {
            // Fallback to deep link route
            val deepLinkDetails = runCatching { savedStateHandle.toRoute<DeepLinkIncidentDetails>() }.getOrNull()
            if (deepLinkDetails != null) {
                _userId = deepLinkDetails.userIdFromState
                id = deepLinkDetails.idFromDeepLink
            } else{
                id = -1
            }
        }

        viewModelScope.launch {
            getDetails(id)
//            getEvents(id)
//            getIncidentApp(id)
        }
        /*if (AppState.currentUser.value?.role == UserType.USER.label){
            addOpenedComment(id)
        }*/
    }

    fun saveIncident(status: IncidentStatus) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateIncidentUseCase.invoke(
                UpdateIncidentRequest(
                    id = _dataState.value.incident.incidentId ?: 0,
                    contacts = selectedContactRecipients,
                    refStatusCd = status.refStatusCd ?: "",
                    attachment = includeAttachment.value,
                    comment = newComment.value.ifEmpty { null }
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Incident updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun saveComment(comment: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateIncidentUseCase.invoke(
                UpdateIncidentRequest(
                    id = _dataState.value.incident.incidentId ?: 0,
                    comment = comment
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Comment added successfully"))
                reloadComments()
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }
    fun addOpenedComment(incidentId: Int) {
        viewModelScope.launch {
//            _uiEvent.emit(DefaultUiEvent.Loading)
            updateIncidentUseCase.invoke(
                UpdateIncidentRequest(
                    id = incidentId,
                    comment = "Incident opened by user - status automatically changed to Awaiting WMRC",
                    refStatusCd = "WaitingForWMRC",
                )
            ).onSuccess {
//                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Comment added successfully"))
//                setCommentsState(DataState.Idle, _dataState.value.comments)
//                getComments()
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun reloadComments() {
        viewModelScope.launch {
            setCommentsState(DataState.Idle, emptyList())
            getComments()
        }
    }

    fun updateDataSelection(commonDataState: CommonDataState) {
        categorizationInfoCardViewModel.populateCategoriesData(
            commonDataState.appTypesList,
            commonDataState.guidelinesCategoriesList.values.flatten(),
            _dataState.value.incidentApp?.categorization,
            onChange = { info -> }
        )
    }

    fun loadIncident(id: Int, commentId: Int?) {
        _fromCommentId = commentId
        viewModelScope.launch {
            selectedContactRecipients.clear()
            includeAttachment.value = false
            newComment.value = ""
//            bitmap.value = null
            bitmapTitle.value = ""
            bitmapDescription.value = ""
            setDetailsState(Incident())
            setCommentsState(DataState.Idle, emptyList())
            setCombineSystemIncidentsState(DataState.Idle, emptyList())
            setAppImageState(DataState.Idle, "", null)
            getDetails(id)
//            getEvents(id)
//            getIncidentApp(id)
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getIncidentDetailsUseCase.invoke(id).onSuccess { incident ->
                incidentNotFound.value = false
                setDetailsState(incident)
                val isOwnIncident = incident.userId == AppState.currentUser.value?.userId

                if (isOwnIncident) {
                    if (!PermissionsManager.canViewModule(Module.MyIncidents.View)) {
                        setHasAccessErrorState("The page you're trying to access has restricted access.")
                        return@launch
                    }
                    _userId = incident.userId
                } else {
                    if (!PermissionsManager.canViewModule(Module.LocalIncidents.View)) {
                        val message = if (_userId != null) {
                            "You can only view your own incidents. This incident belongs to another user."
                        } else {
                            "The page you're trying to access has restricted access."
                        }
                        setHasAccessErrorState(message)
                        return@launch
                    }
                    _userId = null
                }


                getEvents(id, incident.eventDate)
                getIncidentApp(id)
                if (incident.userId != null) {
                    getUserContacts()
                }
                loadIncidentsToCombine()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                incidentNotFound.value = true
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private suspend fun setHasAccessErrorState(data: String?) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(hasAccessError = data)
            }
        }
    }

    private suspend fun setDetailsState(data: Incident) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(incident = data)
            }
        }
    }

    private fun getUserContacts() {
        viewModelScope.launch {
            getIncidentUserContactsUseCase.invoke(
                userId = _dataState.value.incident.userId ?: -1,
                activeYN = "Y"
            ).onSuccess {
//                selectedContactRecipients.add(it.data?.values?.first()?.contactLinkId)
                it.data?.filter { it -> it.key.name.contains("PRIMARY") }?.let { it ->
                    selectedContactRecipients.add(it.values.first().contactLinkId)
                }
                includeAttachment.value = true
                setUserContactsState(it.data ?: emptyMap())
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private suspend fun setUserContactsState(data: Map<ContactCategory, Contact>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(contacts = data)
            }
        }
    }

    suspend fun updateStatusesList(data: List<IncidentStatus>) {
        var arr = data.filter { it.description != "UNREVIEWED" }
        setStatusesState(DataState.Success, arr)
    }

    private suspend fun setStatusesState(state: DataState, data: List<IncidentStatus>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(statusesState = state, statusesList = data)
            }
        }
    }

    private var eventsJob: Job? = null
    private fun getEvents(id: Int, eventDate: String?) {
        eventsJob?.cancel()
        eventsJob = viewModelScope.launch {
            setEventsState(DataState.Loading, emptyList())
            val dateFilter = eventDate
                ?.let { getEventDateRange(it, DATE_FORMAT) }
                ?.let { (startDate, endDate) ->
                    "<=::$endDate||>=::$startDate"
                }
            getFilteredEventsUseCase.invoke(
                GetEventsRequest(
                    incidentId = id.toString(), pagination = "false", perPage = null, date = dateFilter
                )
            ).onSuccess {
                setEventsState(DataState.Success, it.data ?: emptyList())
            }.onFailure {
                if (it !is CancellationException) {
                    setEventsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setEventsState(state: DataState, data: List<Event>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(eventsState = state, events = data)
            }
        }
    }

    private var commentsJob: Job? = null
    fun getComments() {
        if (_dataState.value.commentsState == DataState.Idle) {
            commentsJob?.cancel()
            commentsJob = viewModelScope.launch {
                setCommentsState(DataState.Loading, emptyList())
                getIncidentCommentsUseCase.invoke(
                    _dataState.value.incident.incidentId ?: 0
                ).onSuccess {
                    setCommentsState(DataState.Success, it)
                }.onFailure {
                    if (it !is CancellationException) {
                        setCommentsState(DataState.Error(it.message ?: ""), emptyList())
                    }
                }
            }
        }
    }

    private suspend fun setCommentsState(state: DataState, data: List<CommentData>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(commentsState = state, comments = data)
            }
        }
    }

    fun loadIncidentsToCombine() {
        viewModelScope.launch {
            setCombineIncidentsState(DataState.Idle, emptyList())
            getIncidentsToCombine()
        }
    }

    private var incidentToCombineJob: Job? = null
    private fun getIncidentsToCombine() {
        if (_dataState.value.combineIncidentsState == DataState.Idle) {
            incidentToCombineJob?.cancel()
            incidentToCombineJob = viewModelScope.launch {
                setCombineIncidentsState(DataState.Loading, emptyList())
                getIncidentsToCombineUseCase.invoke(
                    _dataState.value.incident.incidentId ?: 0,
                    userId = _dataState.value.incident.userId ?: 0,
                    createdDate = _dataState.value.incident.createdAt ?: ""
                ).onSuccess {
                    setCombineIncidentsState(DataState.Success, it)
                }.onFailure {
                    if (it !is CancellationException) {
                        setCombineIncidentsState(DataState.Error(it.message ?: ""), emptyList())
                    }
                }
            }
        }
    }

    private suspend fun setCombineIncidentsState(state: DataState, data: List<Incident>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(combineIncidentsState = state, combineIncidents = data)
            }
        }
    }

    fun combineSelectedIncidents(incidents: List<Incident>, completion: () -> Unit) {
        viewModelScope.launch {
            combineIncidentsUseCase.invoke(
                CombineIncidentsRequest(
                    incidentId = _dataState.value.incident.incidentId ?: 0,
                    incidentIds = incidents.map { it.incidentId ?: 0 },
                )
            ).onSuccess {
                completion()
            }.onFailure {
                completion()
            }
        }
    }

    private fun getIncidentApp(id: Int) {
        viewModelScope.launch {
            setIncidentAppState(DataState.Loading, null)
            getIncidentAppUseCase.invoke(
                id
            ).onSuccess {
                setIncidentAppState(DataState.Success, it)
                checkForImage(it)
            }.onFailure {
                setIncidentAppState(DataState.Error(it.message ?: ""), null)
            }
        }
    }

    private fun checkForImage(appInfo: IncidentApp?) {
        if (appInfo?.appPackageName != null) {
            if (appInfo.trackViewUrl != null) {
                generateAppImage(appInfo.trackViewUrl)
            } else {
                generateAppImage("https://play.google.com/store/apps/details?id=${appInfo.appPackageName}")
            }
        } else if (_dataState.value.incident.name != null && UrlValidator().validate(_dataState.value.incident.name!!).isValid) {
            generateAppImage(_dataState.value.incident.name!!)
        }
    }

    private fun generateAppImage(url: String) {
        viewModelScope.launch {
            fetchAppScrapeData(url)
            val score: Double = _dataState.value.incident.score?.toDoubleOrNull() ?: 0.0
            if (score <= 900) {
                setAppImageState(DataState.Loading, "")
                generateAppImageUseCase.invoke(url).onSuccess { bitmap ->
                    setAppImageState(DataState.Success, "", bitmap = bitmap)
                }.onFailure { error ->
                    setAppImageState(DataState.Idle, "")
                }
            }
        }
    }

    private fun fetchAppScrapeData(url: String) {
        viewModelScope.launch {
            getAppScrapeDataUseCase.invoke(url).onSuccess { data ->
                bitmapTitle.value = data.title
                bitmapDescription.value = data.description
            }.onFailure { error ->
            }
        }
    }

    private fun setAppImageState(state: DataState, data: String, bitmap: Bitmap? = null) {
        _dataState.update {
            it.copy(appImageState = state, appImageUrl = data, appImage = bitmap)
        }
    }

    private suspend fun setIncidentAppState(state: DataState, data: IncidentApp?) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(incidentAppState = state, incidentApp = data)
            }
        }
    }

    fun loadSystemIncidentsToCombine() {
        viewModelScope.launch {
            getSystemIncidentsToCombine()
        }
    }

    private var systemIncidentToCombineJob: Job? = null
    private fun getSystemIncidentsToCombine() {
        if (_dataState.value.combineSystemIncidentsState == DataState.Idle) {
            systemIncidentToCombineJob?.cancel()
            systemIncidentToCombineJob = viewModelScope.launch {
                setCombineSystemIncidentsState(DataState.Loading, emptyList())
                getIncidentsToCombineUseCase.invoke(
                    _dataState.value.incident.incidentId ?: 0,
                    userId = null,
                    createdDate = _dataState.value.incident.createdAt ?: ""
                ).onSuccess {
                    setCombineSystemIncidentsState(DataState.Success, it)
                }.onFailure {
                    if (it !is CancellationException) {
                        setCombineSystemIncidentsState(
                            DataState.Error(it.message ?: ""),
                            emptyList()
                        )
                    }
                }
            }
        }
    }

    private suspend fun setCombineSystemIncidentsState(state: DataState, data: List<Incident>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(combineSystemIncidentsState = state, combineSystemIncidents = data)
            }
        }
    }
}

data class IncidentDetailsState(

    val hasAccessError: String? = null,
    val incident: Incident = Incident(),

    val incidentAppState: DataState = DataState.Idle,
    val incidentApp: IncidentApp? = null,

    val appImageState: DataState = DataState.Idle,
    val appImageUrl: String = "",
    val appImage: Bitmap? = null,

    val eventsState: DataState = DataState.Loading,
    val events: List<Event> = emptyList(),

    val commentsState: DataState = DataState.Idle,
    val comments: List<CommentData> = emptyList(),

    val contacts: Map<ContactCategory, Contact> = emptyMap(),

    val statusesState: DataState = DataState.Loading,
    val statusesList: List<IncidentStatus> = emptyList(),

    val combineIncidentsState: DataState = DataState.Idle,
    val combineIncidents: List<Incident> = emptyList(),

    val combineSystemIncidentsState: DataState = DataState.Idle,
    val combineSystemIncidents: List<Incident> = emptyList(),

    )