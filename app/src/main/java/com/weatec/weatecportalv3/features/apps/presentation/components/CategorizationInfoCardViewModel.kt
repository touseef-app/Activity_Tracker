package com.weatec.weatecportalv3.features.apps.presentation.components

import androidx.compose.runtime.mutableStateOf
import com.weatec.weatecportalv3.features.apps.data.AppCategorization
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.data.DeviceState
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel

class CategorizationInfoCardViewModel {

    var otherDevicesState = mutableStateOf<DeviceState?>(DeviceState())
    var otherMDMState = mutableStateOf<DeviceState?>(DeviceState())
    var phonesState = mutableStateOf<DeviceState?>(DeviceState())
    var phonesMDMState = mutableStateOf<DeviceState?>(DeviceState())

    var enableOtherMDMTraffic = mutableStateOf(false)
    var enablePhonesTraffic = mutableStateOf(false)
    var enablePhonesMDMTraffic = mutableStateOf(false)

    fun updateOtherDeviceState(deviceState: DeviceState?) {
        otherDevicesState.value = deviceState
        if (!enableOtherMDMTraffic.value) {
            otherMDMState.value = deviceState
        }
        if (!enablePhonesTraffic.value) {
            updatePhoneState(deviceState)
        }
    }

    fun updatePhoneState(deviceState: DeviceState?) {
        phonesState.value = deviceState
        if (!enablePhonesMDMTraffic.value) {
            updatePhonesMDMState(deviceState)
        }
    }

    fun updateOtherMDMState(deviceState: DeviceState?) {
        otherMDMState.value = deviceState
    }

    fun updatePhonesMDMState(deviceState: DeviceState?) {
        phonesMDMState.value = deviceState
    }

    fun enableDisablePhonesTraffic(enable: Boolean) {
        enablePhonesTraffic.value = enable
        if (!enable) {
            updatePhoneState(otherDevicesState.value)
        }
    }

    fun enableDisablePhonesMDMTraffic(enable: Boolean) {
        enablePhonesMDMTraffic.value = enable
        if (!enable) {
            updatePhonesMDMState(phonesState.value)
        }
    }

    fun enableDisableOtherMDMTraffic(enable: Boolean) {
        enableOtherMDMTraffic.value = enable
        if (!enable) {
            updateOtherMDMState(otherDevicesState.value)
        }
    }

    fun populateCategoriesData(
        appTypes: List<AppType>,
        appGuidelineCategories: List<AppGuidelineCategory>,
        categorization: AppCategorization?,
        onChange: (categorization: AppCategorization) -> Unit
    ) {

        categorization?.let {

            enableOtherMDMTraffic.value = it.sameScoringOtherMDM == false
            enablePhonesTraffic.value = it.sameScoring == false
            enablePhonesMDMTraffic.value = it.sameScoringMDM == false

            it.otherPhoneMdmDevice?.let { it ->
                phonesMDMState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherMdmDevice?.let { it ->
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherMDMState(state)
            }

            it.phone?.let { it ->
                phonesState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherDevice?.let { it ->
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherDeviceState(state)
            }
        }
    }
}