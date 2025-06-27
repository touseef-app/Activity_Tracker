package com.example.weatec.features.apps.presentation.edit_app_screen

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import coil.util.CoilUtils.result
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppDeviceCategory
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.data.api.GetAppsRequest
import com.example.weatec.features.apps.domain.usecase.AssignAppToUserUseCase
import com.example.weatec.features.apps.domain.usecase.CategorizeNewAppUseCase
import com.example.weatec.features.apps.domain.usecase.DeleteAppUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppInstallerSourcesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppsUseCase
import com.example.weatec.features.apps.domain.usecase.GetSameCategoryAppsUseCase
import com.example.weatec.features.apps.domain.usecase.GetUniqueNewAppUseCase
import com.example.weatec.features.apps.domain.usecase.GetUserAssignedAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.SkipNewAppUseCase
import com.example.weatec.features.apps.domain.usecase.UnGroupAppUseCase
import com.example.weatec.features.apps.domain.usecase.UpdateAppDetailsUseCase
import com.example.weatec.features.apps.navigation.EditApp
import com.example.weatec.features.apps.navigation.UserAppsList
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.api.GetAppEventsRequest
import com.example.weatec.features.usage_record.data.api.GetEventsCountRequest
import com.example.weatec.features.usage_record.domain.use_case.GetAppEventsUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventsCountUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetFilterUsersUseCase
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class EditAppViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAppDetailsUseCase: GetAppDetailsUseCase,
    private val getAppInstallerSourcesUseCase: GetAppInstallerSourcesUseCase,
    private val getEventsCountUseCase: GetEventsCountUseCase,
    private val getSameCategoryAppsUseCase: GetSameCategoryAppsUseCase,
    private val getAppEventsUseCase: GetAppEventsUseCase,
    private val updateAppDetailsUseCase: UpdateAppDetailsUseCase,
    private val deleteAppUseCase: DeleteAppUseCase,
    private val unGroupAppUseCase: UnGroupAppUseCase,
    private val getUniqueNewAppUseCase: GetUniqueNewAppUseCase,
    private val skipNewAppUseCase: SkipNewAppUseCase,
    private val categorizeNewAppUseCase: CategorizeNewAppUseCase,
    private val getAppsUseCase: GetAppsUseCase,
    private val getUserAssignedAppDetailsUseCase: GetUserAssignedAppDetailsUseCase,
    private val assignAppToUserUseCase: AssignAppToUserUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(DataState())
    val dataState = _dataState.asStateFlow()

    private val _selectedAppGroup = MutableStateFlow<AppGroup?>(null)
    val selectedAppGroup: StateFlow<AppGroup?> = _selectedAppGroup.asStateFlow()

    var otherDevicesState = mutableStateOf<DeviceState?>(DeviceState())
    var otherMDMState = mutableStateOf<DeviceState?>(DeviceState())
    var phonesState = mutableStateOf<DeviceState?>(DeviceState())
    var phonesMDMState = mutableStateOf<DeviceState?>(DeviceState())

    var enableOtherMDMTraffic = mutableStateOf(false)
    var enablePhonesTraffic = mutableStateOf(false)
    var enablePhonesMDMTraffic = mutableStateOf(false)

    var reviewerNotes = mutableStateOf("")
    var selectedUser = mutableStateOf<User?>(null)

    var selectedInstallerSources = mutableStateListOf<InstallerSource>()
    var installerSourcesList: List<InstallerSource> = emptyList()
    val tempInstallerSourcesList: SnapshotStateList<InstallerSource> = mutableStateListOf()

    var selectedSameCategoryApps = mutableStateListOf<App>()

    val isNewApp: Boolean

    private val _isShowingUserAppList = MutableStateFlow(false)
    val isShowingUserAppList: StateFlow<Boolean> = _isShowingUserAppList.asStateFlow()

    init {

        viewModelScope.launch {
            _selectedAppGroup.collect { newValue ->
                if (newValue?.id != null) {
                    getAppsList()
                } else {
                    setSameCategoryAppsState(DataState.NoDataFound, emptyList())
                }
            }
        }
        if (savedStateHandle.toRoute<EditApp>().userAppList != null) {
            _isShowingUserAppList.value = true
        }
        val appId: Int? = if (savedStateHandle.get<EditApp>("route") != null) {
            savedStateHandle.get<EditApp>("route")?.id
        } else {
            savedStateHandle.toRoute<EditApp>().id
        }
        if (appId != null) {
            isNewApp = false
            if (_isShowingUserAppList.value) {
                getUserAssignedAppDetails(appId)
            } else {
                getDetails(appId)
            }
            getAppInstallerSourcesList(appId)
//            getSameCategoryApps(appId)
        } else {
            isNewApp = true
            getUniqueNewApp()
        }
    }

    fun onAssignToUserClick() {
        _isShowingUserAppList.value = true
        getUserAssignedAppDetails(_dataState.value.appInfo.id ?: 0)
    }

    fun selectAppGroup(group: AppGroup?) {
        _selectedAppGroup.value = group
    }

    fun deleteApp() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteAppUseCase.invoke(dataState.value.appInfo.id ?: 0).onSuccess {
                _uiEvent.emit(DefaultUiEvent.RecordDeleted("App deleted successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun ungroup() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            unGroupAppUseCase.invoke(dataState.value.appInfo.id ?: 0).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("App ungrouped successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun save() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            if (isNewApp && (otherDevicesState.value?.selectedGuideline?.name == "NewApp" || phonesState.value?.selectedGuideline?.name == "NewApp") || otherMDMState.value?.selectedGuideline?.name == "NewApp" || phonesMDMState.value?.selectedGuideline?.name == "NewApp") {
                _uiEvent.emit(DefaultUiEvent.Error("Category for Fields cannot be \"NewApp\" Please select a different category"))
                return@launch
            }
            var updatedModel = _dataState.value.appInfo.copy(
                appDescription = reviewerNotes.value,
                appGroupId = selectedAppGroup.value?.id,
                sources = selectedInstallerSources.map { it.id })
            updatedModel = updatedModel.copy(
                categorization = updatedModel.categorization?.copy(
                    otherDevice = (updatedModel.categorization.otherDevice
                        ?: AppDeviceCategory()).copy(
                        categoryName = otherDevicesState.value?.selectedGuideline?.name,
                        categoryId = otherDevicesState.value?.selectedGuideline?.id,
                        appTypeNr = otherDevicesState.value?.selectedAppType?.appTypeId,
                        categoryLevel = otherDevicesState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = otherDevicesState.value?.manualScore
                    ),
                    phone = (updatedModel.categorization.phone ?: AppDeviceCategory()).copy(
                        categoryName = phonesState.value?.selectedGuideline?.name,
                        categoryId = phonesState.value?.selectedGuideline?.id,
                        appTypeNr = phonesState.value?.selectedAppType?.appTypeId,
                        categoryLevel = phonesState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = phonesState.value?.manualScore
                    ),
                    otherMdmDevice = (updatedModel.categorization.otherMdmDevice
                        ?: AppDeviceCategory()).copy(
                        categoryName = otherMDMState.value?.selectedGuideline?.name,
                        categoryId = otherMDMState.value?.selectedGuideline?.id,
                        appTypeNr = otherMDMState.value?.selectedAppType?.appTypeId,
                        categoryLevel = otherMDMState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = otherMDMState.value?.manualScore
                    ),
                    otherPhoneMdmDevice = (updatedModel.categorization.otherPhoneMdmDevice
                        ?: AppDeviceCategory()).copy(
                        categoryName = phonesMDMState.value?.selectedGuideline?.name,
                        categoryId = phonesMDMState.value?.selectedGuideline?.id,
                        appTypeNr = phonesMDMState.value?.selectedAppType?.appTypeId,
                        categoryLevel = phonesMDMState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = phonesMDMState.value?.manualScore
                    ),
                    sameScoring = !enablePhonesTraffic.value,
                    sameScoringMDM = !enablePhonesMDMTraffic.value,
                    sameScoringOtherMDM = !enableOtherMDMTraffic.value
                )
            )
            if (isShowingUserAppList.value) {
                assignAppToUser(updatedModel)
            } else if (isNewApp) {
                categorizeNewApp(updatedModel)
            } else {
                updateApp(updatedModel)
            }
        }
    }

    private fun assignAppToUser(updatedModel: App) {
        if (selectedUser.value != null) {
            viewModelScope.launch {
                assignAppToUserUseCase.invoke(
                    updatedModel.copy(
                        userId = selectedUser.value!!.userId,
                        appId = _dataState.value.appInfo.id,
                        _method = null
                    )
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("App assigned successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
            }
        }
    }

    private fun updateApp(updatedModel: App) {
        viewModelScope.launch {
            updateAppDetailsUseCase.invoke(updatedModel).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("App updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private fun categorizeNewApp(updatedModel: App) {
        viewModelScope.launch {
            categorizeNewAppUseCase.invoke(updatedModel.copy(_method = null)).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("App categorized successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun updateDataSelection(commonDataState: CommonDataState) {
        if (isShowingUserAppList.value) {
            selectedUser.value =
                commonDataState.usersList.firstOrNull { it.userId == _dataState.value.appInfo.userId }
        }
        _selectedAppGroup.value =
            commonDataState.appGroupsList.firstOrNull { it.id == _dataState.value.appInfo.appGroupId }
        installerSourcesList = commonDataState.installerSourcesList
        populateCategoriesData(
            commonDataState.appTypesList, commonDataState.guidelinesCategoriesList.values.flatten()
        )
        updateTempInstallerSourcesList()
    }

    fun updateTempInstallerSourcesList() {
        tempInstallerSourcesList.clear()
        tempInstallerSourcesList.addAll(installerSourcesList.filterNot {
            selectedInstallerSources.contains(
                it
            )
        })
    }

    fun updateOtherDeviceState(deviceState: DeviceState?) {
        otherDevicesState.value = deviceState
        if (enableOtherMDMTraffic.value == false) {
            otherMDMState.value = deviceState
        }
        if (enablePhonesTraffic.value == false) {
            phonesState.value = deviceState
        }
        if (enablePhonesMDMTraffic.value == false) {
            phonesMDMState.value = deviceState
        }
    }

    fun updatePhoneState(deviceState: DeviceState?) {
        phonesState.value = deviceState
    }

    fun updateOtherMDMState(deviceState: DeviceState?) {
        otherMDMState.value = deviceState
        if (enablePhonesMDMTraffic.value == false) {
            phonesMDMState.value = deviceState
        }
    }

    fun updatePhonesMDMState(deviceState: DeviceState?) {
        phonesMDMState.value = deviceState
    }

    fun enableDisablePhonesTraffic(enable: Boolean) {
        enablePhonesTraffic.value = enable
        if (!enable) {
            phonesState.value = otherDevicesState.value
        }
    }

    fun enableDisablePhonesMDMTraffic(enable: Boolean) {
        enablePhonesMDMTraffic.value = enable
        if (!enable) {
            phonesMDMState.value = otherMDMState.value
        }
    }

    fun enableDisableOtherMDMTraffic(enable: Boolean) {
        enableOtherMDMTraffic.value = enable
        if (!enable) {
            otherMDMState.value = otherDevicesState.value
        }
    }

    private fun populateCategoriesData(
        appTypes: List<AppType>, appGuidelineCategories: List<AppGuidelineCategory>
    ) {
        val appInfo = _dataState.value.appInfo
        appInfo.categorization?.let {

            enableOtherMDMTraffic.value = it.sameScoringOtherMDM == false
            enablePhonesTraffic.value = it.sameScoring == false
            enablePhonesMDMTraffic.value = it.sameScoringMDM == false

            it.otherPhoneMdmDevice?.let {
                phonesMDMState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherMdmDevice?.let {
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherMDMState(state)
            }

            it.phone?.let {
                phonesState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherDevice?.let {
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherDeviceState(state)
            }
        }
    }

    fun skipNewApp() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            skipNewAppUseCase.invoke(_dataState.value.appInfo.id ?: 0).onSuccess {
                getUniqueNewApp()
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private fun getUniqueNewApp() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUniqueNewAppUseCase.invoke().onSuccess {
                setAppDetailsState(it)
                reviewerNotes.value = it.appDescription ?: ""
                getEventsCount(1)
                getEventsCount(2)
//                getSameCategoryApps(it.id ?: 0)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private fun getUserAssignedAppDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserAssignedAppDetailsUseCase.invoke(id).onSuccess {
                setAppDetailsState(it)
                reviewerNotes.value = it.appDescription ?: ""
                getEventsCount(1)
                getEventsCount(2)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppDetailsUseCase.invoke(id).onSuccess {
                setAppDetailsState(it)
                reviewerNotes.value = it.appDescription ?: ""
                getEventsCount(1)
                getEventsCount(2)
                getAppEvents()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private fun setAppDetailsState(data: App) {
        _dataState.update {
            it.copy(appInfo = data)
        }
    }

    private fun getAppInstallerSourcesList(id: Int) {
        viewModelScope.launch {
            getAppInstallerSourcesUseCase.invoke(id).onSuccess { result ->
                selectedInstallerSources.clear()
                selectedInstallerSources.addAll(result)
                setAppInstallerSourcesState(result)
                updateTempInstallerSourcesList()
            }.onFailure { error ->
                setAppInstallerSourcesState(emptyList())
            }
        }
    }

    private fun setAppInstallerSourcesState(data: List<InstallerSource>) {
        _dataState.update {
            it.copy(appInstallerSourcesList = data)
        }
    }

    private fun getEventsCount(categoryId: Int) {
        viewModelScope.launch {
            getEventsCountUseCase.invoke(
                GetEventsCountRequest(
                    categoryTypeNr = categoryId,
                    appPackageName = _dataState.value.appInfo.appPackageName ?: "",
                    appPlatform = _dataState.value.appInfo.appPlatform ?: "",
                )
            ).onSuccess { result ->
                if (categoryId == 2) setPhoneEventsCountState(result) else setOtherDeviceEventsCountState(
                    result
                )
            }.onFailure { error ->
                setPhoneEventsCountState(0)
            }
        }
    }

    private fun setPhoneEventsCountState(data: Int) {
        _dataState.update {
            it.copy(phoneEventsCount = data)
        }
    }

    private fun getAppEvents() {
        viewModelScope.launch {
            setAppEventsState(DataState.Loading, emptyList())
            getAppEventsUseCase.invoke(
                GetAppEventsRequest(
                    appTitle = _dataState.value.appInfo.appTitle ?: "",
                    appPackageName = _dataState.value.appInfo.appPackageName ?: "",
                    appPlatform = _dataState.value.appInfo.appPlatform ?: "",
                    limit = 5
                )
            ).onSuccess { result ->
                val state = if (result.isEmpty()) DataState.NoDataFound else DataState.Success
                setAppEventsState(state, result)
            }.onFailure { error ->
                setAppEventsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setAppEventsState(state: DataState, data: List<Event>) {
        _dataState.update {
            it.copy(appEventsState = state, appEventsList = data)
        }
    }

    private fun setOtherDeviceEventsCountState(data: Int) {
        _dataState.update {
            it.copy(otherDeviceEventsCount = data)
        }
    }

    private fun getSameCategoryApps(id: Int) {
        viewModelScope.launch {
            setSameCategoryAppsState(DataState.Loading, emptyList())
            getSameCategoryAppsUseCase.invoke(id).onSuccess { result ->
                val state = if (result.isEmpty()) DataState.NoDataFound else DataState.Success
                setSameCategoryAppsState(state, result)
            }.onFailure { error ->
                setSameCategoryAppsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setSameCategoryAppsState(state: DataState, data: List<App>) {
        _dataState.update {
            it.copy(sameCategoryAppsListState = state, sameCategoryAppsList = data)
        }
    }

    private fun getAppsList() {
        viewModelScope.launch {
            setSameCategoryAppsState(DataState.Loading, emptyList())
            getAppsUseCase.invoke(
                GetAppsRequest(
                    appGroupId = selectedAppGroup.value?.id,
                    page = null,
                    perPage = null,
                )
            ).onSuccess {
                val result = it.data ?: emptyList()
                val state = if (result.isEmpty()) DataState.NoDataFound else DataState.Success
                setSameCategoryAppsState(state, result)
            }.onFailure { error ->
                setSameCategoryAppsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }
}

data class DataState(

    val appInfo: App = App(),

    val appInstallerSourcesList: List<InstallerSource> = emptyList(),

    val phoneEventsCount: Int = 0,
    val otherDeviceEventsCount: Int = 0,

    val sameCategoryAppsListState: DataState = DataState.NoDataFound,
    val sameCategoryAppsList: List<App> = emptyList(),

    val appEventsState: DataState = DataState.Idle,
    val appEventsList: List<Event> = emptyList(),

    )

data class DeviceState(
    val selectedGuideline: AppGuidelineCategory? = null,
    val selectedAppType: AppType? = null,
    val selectedCategoryLevel: AppCategoryLevel? = null,
    val manualScore: String? = null
)