package com.weatec.weatecportalv3.features.apps.presentation.app_groups.edit_app_group

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppCategorization
import com.weatec.weatecportalv3.features.apps.data.AppDeviceCategory
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.api.UpdateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppGroupDetailUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppsInGroupUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.UpdateAppGroupUseCase
import com.weatec.weatecportalv3.features.apps.navigation.EditAppGroup
import com.weatec.weatecportalv3.features.apps.presentation.components.CategorizationInfoCardViewModel
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.CommonDataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppGroupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val updateAppGroupUseCase: UpdateAppGroupUseCase,
    private val getAppsInGroupUseCase: GetAppsInGroupUseCase,
    private val getAppGroupDetailUseCase: GetAppGroupDetailUseCase,
) : ViewModel() {
    val appGroupId: Int = checkNotNull(savedStateHandle.toRoute<EditAppGroup>().appGroupId)

    val showLoader = mutableStateOf(true)
    val showAppsLoader = mutableStateOf(false)
    val appGroupName = mutableStateOf("")
    val validateForm = mutableStateOf(false)

    private var _dataState = MutableStateFlow(GroupState())
    val dataState = _dataState.asStateFlow()

    var categorizationInfoCardViewModel = mutableStateOf(CategorizationInfoCardViewModel())

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _appsInGroup = mutableStateOf<List<App>>(emptyList())
    val appsInGroup: State<List<App>> = _appsInGroup

    init {
        getAppGroupDetail()
        getAppsInGroup(currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getAppsInGroup(currentPage + 1)
        }
    }

    fun updateAppGroup() {
        viewModelScope.launch {
            val otherDevicesState = categorizationInfoCardViewModel.value.otherDevicesState
            val otherMDMState = categorizationInfoCardViewModel.value.otherMDMState
            val phonesState = categorizationInfoCardViewModel.value.phonesState
            val phonesMDMState = categorizationInfoCardViewModel.value.phonesMDMState
            val enableOtherMDMTraffic = categorizationInfoCardViewModel.value.enableOtherMDMTraffic
            val enablePhonesTraffic = categorizationInfoCardViewModel.value.enablePhonesTraffic
            val enablePhonesMDMTraffic =
                categorizationInfoCardViewModel.value.enablePhonesMDMTraffic
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateAppGroupUseCase.invoke(
                groupId = appGroupId,
                body = UpdateAppGroupRequest(
                    activeYN = dataState.value.appGroupDetail.activeYn ?: "",
                    appGroupName = appGroupName.value,
                    appIds = appsInGroup.value.mapNotNull { it.id },
                    categorization = AppCategorization(
                        otherDevice = (_dataState.value.appGroupDetail.categorization?.otherDevice
                            ?: AppDeviceCategory()).copy(
                            categoryName = otherDevicesState.value?.selectedGuideline?.name,
                            categoryId = otherDevicesState.value?.selectedGuideline?.id,
                            appTypeNr = otherDevicesState.value?.selectedAppType?.appTypeId,
                            categoryLevel = otherDevicesState.value?.selectedCategoryLevel?.categoryLevelCD,
                            manualScoreNr = otherDevicesState.value?.manualScore
                        ),
                        phone = (_dataState.value.appGroupDetail.categorization?.phone ?: AppDeviceCategory()).copy(
                            categoryName = phonesState.value?.selectedGuideline?.name,
                            categoryId = phonesState.value?.selectedGuideline?.id,
                            appTypeNr = phonesState.value?.selectedAppType?.appTypeId,
                            categoryLevel = phonesState.value?.selectedCategoryLevel?.categoryLevelCD,
                            manualScoreNr = phonesState.value?.manualScore
                        ),
                        otherMdmDevice = (_dataState.value.appGroupDetail.categorization?.otherMdmDevice
                            ?: AppDeviceCategory()).copy(
                            categoryName = otherMDMState.value?.selectedGuideline?.name,
                            categoryId = otherMDMState.value?.selectedGuideline?.id,
                            appTypeNr = otherMDMState.value?.selectedAppType?.appTypeId,
                            categoryLevel = otherMDMState.value?.selectedCategoryLevel?.categoryLevelCD,
                            manualScoreNr = otherMDMState.value?.manualScore
                        ),
                        otherPhoneMdmDevice = (_dataState.value.appGroupDetail.categorization?.otherPhoneMdmDevice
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
            ).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    private fun getAppsInGroup(page: Int) {
        viewModelScope.launch {
//            _uiEvent.emit(DefaultUiEvent.Loading)
            showAppsLoader.value = true
            getAppsInGroupUseCase.invoke(
                groupId = appGroupId.toString(), order = "desc", page = page, null
            ).onSuccess { result ->
                _appsInGroup.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                showAppsLoader.value = false
            }.onFailure { error ->
                showAppsLoader.value = false
            }
        }
    }

    fun addApps(apps: List<App>) {

        val newApps = apps.filter { newApp -> _appsInGroup.value.none { it.id == newApp.id } }
        _appsInGroup.value += newApps
    }

    fun removeApp(app: App) {
        _appsInGroup.value -= app
    }

    private fun getAppGroupDetail() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppGroupDetailUseCase.invoke(
                groupId = appGroupId
            ).onSuccess { result ->
                result.firstOrNull()?.let {
                    appGroupName.value = it.name ?: ""

                    var appGroup: AppGroup = it
                    var categorization = it.categorization ?: AppCategorization()
                    if (categorization.otherDevice == null) {
                        categorization = categorization.copy(
                            otherDevice = AppDeviceCategory(
                                categoryId = 163,
                                manualScoreNr = "0",
                                appTypeNr = 3,
                                categoryLevel = "High Green"
                            ),
                        )
                    }
                    if (categorization.phone == null) {
                        categorization = categorization.copy(
                            phone = AppDeviceCategory(
                                categoryId = 163,
                                manualScoreNr = "0",
                                appTypeNr = 3,
                                categoryLevel = "High Green"
                            ),
                            sameScoring = false,
                        )
                    }
                    if (categorization.otherMdmDevice == null) {
                        categorization = categorization.copy(
                            otherMdmDevice = AppDeviceCategory(
                                categoryId = 163,
                                manualScoreNr = "0",
                                appTypeNr = 3,
                                categoryLevel = "High Green"
                            ),
                            sameScoringOtherMDM = false,
                        )
                    }
                    if (categorization.otherPhoneMdmDevice == null) {
                        categorization = categorization.copy(
                            otherPhoneMdmDevice = AppDeviceCategory(
                                categoryId = 163,
                                manualScoreNr = "0",
                                appTypeNr = 3,
                                categoryLevel = "High Green"
                            ),
                            sameScoringMDM = false
                        )
                    }
                    appGroup = appGroup.copy(categorization = categorization)
                    setAppGroupDetailsState(appGroup)
                }
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    private fun setAppGroupDetailsState(data: AppGroup) {
        _dataState.update {
            it.copy(appGroupDetail = data)
        }
    }

//    private fun setUpdateGroupState(state: DataState) {
//        _dataState.update {
//            it.copy(updateGroupState = state)
//        }
//    }

    fun updateDataSelection(commonDataState: CommonDataState) {
        categorizationInfoCardViewModel.value.populateCategoriesData(
            commonDataState.appTypesList,
            commonDataState.guidelinesCategoriesList.values.flatten(),
            _dataState.value.appGroupDetail.categorization,
            onChange = { info ->
                _dataState.update {
                    it.copy(
                        appGroupDetail = _dataState.value.appGroupDetail.copy(
                            categorization = info
                        )
                    )
                }
            }
        )
    }

//    private fun populateCategoriesData(
//        appTypes: List<AppType>, appGuidelineCategories: List<AppGuidelineCategory>
//    ) {
//        val appGroupInfo = _dataState.value.appGroupDetail
//        appGroupInfo.categorization?.let {
//
//            it.phone?.let {
//                phonesState.value = DeviceState(
//                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
//                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
//                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
//                    manualScore = it.manualScoreNr
//                )
//            }
//
//            it.otherDevice?.let {
//                val state = DeviceState(
//                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
//                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
//                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
//                    manualScore = it.manualScoreNr
//                )
//                updateOtherDeviceState(state)
//            }
//        }
//
//    }


//    fun updateOtherDeviceState(deviceState: DeviceState?) {
//        otherDevicesState.value = deviceState
//        if (!enablePhonesTraffic.value) {
//            phonesState.value = deviceState
//        }
//    }
//
//    fun updatePhoneState(deviceState: DeviceState?) {
//        phonesState.value = deviceState
//    }
//
//    fun enableDisablePhonesTraffic(enable: Boolean) {
//        enablePhonesTraffic.value = enable
//        if (!enable) {
//            phonesState.value = otherDevicesState.value
//        }
//    }

}

data class GroupState(
    val appGroupDetail: AppGroup = AppGroup(),
//    val updateGroupState: DataState = DataState.Idle,

    )

