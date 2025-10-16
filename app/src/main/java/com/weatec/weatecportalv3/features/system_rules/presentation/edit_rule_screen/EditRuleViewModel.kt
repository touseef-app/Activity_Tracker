package com.weatec.weatecportalv3.features.system_rules.presentation.edit_rule_screen

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.system_rules.data.RuleComment
import com.weatec.weatecportalv3.features.system_rules.data.RuleDevice
import com.weatec.weatecportalv3.features.system_rules.data.RuleType
import com.weatec.weatecportalv3.features.system_rules.data.RuleUpdateRequest
import com.weatec.weatecportalv3.features.system_rules.data.RuleUser
import com.weatec.weatecportalv3.features.system_rules.data.api.GetRuleCommentsRequest
import com.weatec.weatecportalv3.features.system_rules.data.toUpdateRequest
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.CreateRuleCommentUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.CreateRuleUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.DeleteRuleUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRuleCommentsUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.GetRuleDetailsUseCase
import com.weatec.weatecportalv3.features.system_rules.domain.usecase.UpdateRuleUseCase
import com.weatec.weatecportalv3.features.system_rules.navigation.EditRuleDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditRuleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRuleDetailsUseCase: GetRuleDetailsUseCase,
    private val updateRuleUseCase: UpdateRuleUseCase,
    private val getRuleCommentsUseCase: GetRuleCommentsUseCase,
    private val createRuleCommentUseCase: CreateRuleCommentUseCase,
    private val deleteRuleUseCase: DeleteRuleUseCase,
    private val createRuleUseCase: CreateRuleUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var keywordsURL = mutableStateOf<String>("")
    var startDate = mutableStateOf<String?>(null)
    var endDate = mutableStateOf<String?>(null)
    var ruleType = mutableStateOf<RuleType?>(null)
    val pointsType = mutableStateOf<String?>(null)
    var email = mutableStateOf<String?>(null)
    var dayOfWeek = mutableStateOf<String?>(null)
    var pointsAdjustNr = mutableStateOf<String?>(null)
    var appPointsAdjustNr = mutableStateOf<String?>(null)
    var phonePointsAdjustNr = mutableStateOf<String?>(null)
    var phoneAppPointsAdjustNr = mutableStateOf<String?>(null)
    var maxScoreNr = mutableStateOf<String?>(null)
    var appMaxScoreNr = mutableStateOf<String?>(null)
    var phoneMaxScoreNr = mutableStateOf<String?>(null)
    var phoneAppMaxScoreNr = mutableStateOf<String?>(null)
    var mdmOtherPointsAdjustNr = mutableStateOf<String?>(null)
    var mdmOtherAppPointsAdjustNr = mutableStateOf<String?>(null)
    var mdmPointsAdjustNr = mutableStateOf<String?>(null)
    var mdmAppPointsAdjustNr = mutableStateOf<String?>(null)
    var mdmOtherMaxScoreNr = mutableStateOf<String?>(null)
    var mdmOtherAppMaxScoreNr = mutableStateOf<String?>(null)
    var mdmMaxScoreNr = mutableStateOf<String?>(null)
    var mdmAppMaxScoreNr = mutableStateOf<String?>(null)
    var temporaryRule = mutableStateOf<Boolean>(false)
    var skipInitialReview = mutableStateOf<Boolean>(false)
    var finalYN = mutableStateOf<Boolean>(false)
    var activeYN = mutableStateOf<Boolean>(true)

    var applyToSpecificUser = mutableStateOf<Boolean>(false)
    val specificUser = mutableStateOf<RuleUser?>(null)

    var applyToSpecificDevice = mutableStateOf<Boolean>(false)
    val specificDevice = mutableStateOf<RuleDevice?>(null)

    var applyToSpecificDeviceType = mutableStateOf<Boolean>(false)
    var specificDeviceTypes = mutableStateListOf<String>()
    val tempDeviceTypesList: SnapshotStateList<String> = mutableStateListOf()

    var applyToSpecificUsageType = mutableStateOf<Boolean>(false)
    val specificUsageType = mutableStateOf<DropdownItem?>(null)
    val usageTypesList: List<DropdownItem> = listOf(
        DropdownItem(label = "URLs & APPs", value = "-1"),
        DropdownItem(label = "URLs", value = "urls"),
        DropdownItem(label = "APPs", value = "apps"),
        DropdownItem(label = "APP REPORT", value = "app_report")
    )

    var applyToSpecificApp = mutableStateOf<Boolean>(false)
    val specificApp = mutableStateOf<String?>(null)

    var applyToSpecificAppGroup = mutableStateOf<Boolean>(false)
    val specificAppGroup = mutableStateOf<Int?>(null)

    var applyToSpecificGroups = mutableStateOf<Boolean>(false)
    val specificGroups = mutableStateListOf<CongregationGroup>()
    val tempGroupsList: SnapshotStateList<CongregationGroup> = mutableStateListOf()

    var applyToSpecificDeviceSourceType = mutableStateOf<Boolean>(false)
    val specificDeviceSourceType = mutableStateOf<String?>(null)

    val ruleComments = mutableStateListOf<RuleComment>()

    var newComment = mutableStateOf<String>("")

    var createdAt = mutableStateOf<String>("")
    var modifiedAt = mutableStateOf<String>("")

    private var _rule = mutableStateOf<Rule?>(null)
    val rule = _rule

    init {
        val ruleId = savedStateHandle.toRoute<EditRuleDetails>().ruleId
        if (ruleId != null) {
            getDetails(ruleId)
        } else {
            viewModelScope.launch {
                _rule.value = Rule()
            }
        }
    }

    fun updateTempGroupsList(sourceList: List<CongregationGroup>) {
        tempGroupsList.clear()
        tempGroupsList.addAll(sourceList.filterNot {
            specificGroups.map { it.groupId }.contains(
                it.groupId
            )
        })
    }

    fun updateTempDeviceTypesList(sourceList: List<String>) {
        tempDeviceTypesList.clear()
        tempDeviceTypesList.addAll(sourceList.filterNot {
            specificDeviceTypes.contains(
                it
            )
        })
    }

    private fun populate() {
        val _rule: Rule? = _rule.value
        keywordsURL.value = _rule?.valueTx ?: ""
        startDate.value = _rule?.startTimeDt ?: ""
        endDate.value = _rule?.endTimeDt ?: ""
        ruleType.value = RuleType(ruleTypeCd = _rule?.refRuleTypeCd)
        pointsType.value = _rule?.adjustTypeCd
        email.value = _rule?.emailTx
        dayOfWeek.value = _rule?.dayOfWeek
        pointsAdjustNr.value = _rule?.pointsAdjustNr
        appPointsAdjustNr.value = _rule?.appPointsAdjustNr
        phonePointsAdjustNr.value = _rule?.phonePointsAdjustNr
        phoneAppPointsAdjustNr.value = _rule?.phoneAppPointsAdjustNr
        maxScoreNr.value = _rule?.maxScoreNr
        appMaxScoreNr.value = _rule?.appMaxScoreNr
        phoneMaxScoreNr.value = _rule?.phoneMaxScoreNr
        phoneAppMaxScoreNr.value = _rule?.phoneAppMaxScoreNr
        mdmOtherPointsAdjustNr.value = _rule?.mdmOtherPointsAdjustNr
        mdmOtherAppPointsAdjustNr.value = _rule?.mdmOtherAppPointsAdjustNr
        mdmPointsAdjustNr.value = _rule?.mdmPointsAdjustNr
        mdmAppPointsAdjustNr.value = _rule?.mdmAppPointsAdjustNr
        mdmOtherMaxScoreNr.value = _rule?.mdmOtherMaxScoreNr
        mdmOtherAppMaxScoreNr.value = _rule?.mdmOtherAppMaxScoreNr
        mdmMaxScoreNr.value = _rule?.mdmMaxScoreNr
        mdmAppMaxScoreNr.value = _rule?.mdmAppMaxScoreNr
        skipInitialReview.value = _rule?.skipInitialReview == "Y"
        finalYN.value = _rule?.finalYn == "Y"
        activeYN.value = _rule?.activYn == "Y"
        createdAt.value = _rule?.creatDt ?: ""
        modifiedAt.value = _rule?.modDt ?: ""
        specificUser.value = _rule?.user
        applyToSpecificUser.value = _rule?.user != null
        specificDevice.value = _rule?.device
        applyToSpecificDevice.value = _rule?.device != null
        specificDeviceTypes.addAll(_rule?.deviceTypeTx?.split(",") ?: emptyList())
        applyToSpecificDeviceType.value = _rule?.deviceTypeTx != null
        specificUsageType.value = usageTypesList.firstOrNull({ it.value == _rule?.usageTypeTx })
        applyToSpecificUsageType.value = _rule?.usageTypeTx != null
        specificApp.value = _rule?.appsTx
        applyToSpecificApp.value = _rule?.appsTx != null
        specificAppGroup.value = _rule?.appGroupRuleId
        applyToSpecificAppGroup.value = _rule?.appGroupRuleId != null
        specificGroups.addAll(_rule?.groups ?: emptyList())
        applyToSpecificGroups.value = _rule?.groups != null && _rule?.groups?.isNotEmpty() == true
        specificDeviceSourceType.value = _rule?.deviceSourceCd
        applyToSpecificDeviceSourceType.value = _rule?.deviceSourceCd != null
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getRuleDetailsUseCase.invoke(id).onSuccess {
                _rule.value = it
                populate()
                getComments()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun getComments() {
        viewModelScope.launch {
            getRuleCommentsUseCase.invoke(GetRuleCommentsRequest(ruleId = _rule.value?.pointsRuleId))
                .onSuccess {
                    ruleComments.clear()
                    ruleComments.addAll(it.data ?: emptyList())
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
        }
    }

    fun saveComment(comment: String) {
        viewModelScope.launch {
            createRuleCommentUseCase.invoke(
                GetRuleCommentsRequest(
                    ruleId = _rule.value?.pointsRuleId, newComment = comment
                )
            ).onSuccess {
                newComment.value = ""
                getComments()
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun validate(): Boolean {
        if (
            (ruleType.value == null || ruleType.value?.ruleTypeCd?.isEmpty() == true) ||
            (pointsType.value == null || pointsType.value?.isEmpty() == true) ||
            (pointsAdjustNr.value == null || pointsAdjustNr.value?.isEmpty() == true) ||
            (appPointsAdjustNr.value == null || appPointsAdjustNr.value?.isEmpty() == true) ||
            (phonePointsAdjustNr.value == null || phonePointsAdjustNr.value?.isEmpty() == true) ||
            (phoneAppPointsAdjustNr.value == null || phoneAppPointsAdjustNr.value?.isEmpty() == true) ||
            (mdmOtherPointsAdjustNr.value == null || mdmOtherPointsAdjustNr.value?.isEmpty() == true) ||
            (mdmOtherAppPointsAdjustNr.value == null || mdmOtherAppPointsAdjustNr.value?.isEmpty() == true) ||
            (mdmPointsAdjustNr.value == null || mdmPointsAdjustNr.value?.isEmpty() == true) ||
            (mdmAppPointsAdjustNr.value == null || mdmAppPointsAdjustNr.value?.isEmpty() == true) ||
            (mdmOtherMaxScoreNr.value == null || mdmOtherMaxScoreNr.value?.isEmpty() == true) ||
            (mdmOtherAppMaxScoreNr.value == null || mdmOtherAppMaxScoreNr.value?.isEmpty() == true) ||
            (mdmMaxScoreNr.value == null || mdmMaxScoreNr.value?.isEmpty() == true) ||
            (mdmAppMaxScoreNr.value == null || mdmAppMaxScoreNr.value?.isEmpty() == true)
        ) {
            return false
        }
        return true
    }

    fun onSave() {
        if (!validate()) {
            return
        }
        var ruleObj = (rule.value ?: Rule())

        var obj = ruleObj.toUpdateRequest()
        var modifiedGroups: MutableMap<Int, String> = mutableMapOf()
        val result = ruleObj.groups?.subtract(specificGroups)
        result?.forEach { modifiedGroups[it.groupId ?: -1] = "delete" }
        specificGroups.forEach { modifiedGroups[it.groupId ?: -1] = "add" }

        obj = obj.copy(
            refRuleTypeCd = ruleType.value?.ruleTypeCd,
            valueTx = keywordsURL.value,
            startTimeDt = if (startDate.value?.isEmpty() == true) null else startDate.value,
            endTimeDt = if (endDate.value?.isEmpty() == true) null else endDate.value,
            adjustTypeCd = pointsType.value,
            emailTx = email.value,
            dayOfWeek = dayOfWeek.value,
            pointsAdjustNr = pointsAdjustNr.value,
            appPointsAdjustNr = appPointsAdjustNr.value,
            phonePointsAdjustNr = phonePointsAdjustNr.value,
            phoneAppPointsAdjustNr = phoneAppPointsAdjustNr.value,
            maxScoreNr = maxScoreNr.value,
            appMaxScoreNr = appMaxScoreNr.value,
            phoneMaxScoreNr = phoneMaxScoreNr.value,
            phoneAppMaxScoreNr = phoneAppMaxScoreNr.value,
            mdmOtherPointsAdjustNr = mdmOtherPointsAdjustNr.value,
            mdmOtherAppPointsAdjustNr = mdmOtherAppPointsAdjustNr.value,
            mdmPointsAdjustNr = mdmPointsAdjustNr.value,
            mdmAppPointsAdjustNr = mdmAppPointsAdjustNr.value,
            mdmOtherMaxScoreNr = mdmOtherMaxScoreNr.value,
            mdmOtherAppMaxScoreNr = mdmOtherAppMaxScoreNr.value,
            mdmMaxScoreNr = mdmMaxScoreNr.value,
            mdmAppMaxScoreNr = mdmAppMaxScoreNr.value,
            skipInitialReview = if (skipInitialReview.value) "Y" else "N",
            finalYn = if (finalYN.value) "Y" else "N",
            activYn = if (activeYN.value) "Y" else "N",
            userId = if (specificUser.value?.userId != null) specificUser.value?.userId.toString() else "",
            deviceId = if (specificDevice.value?.deviceId != null) specificDevice.value?.deviceId else null,
            deviceTypeTx = if (specificDeviceTypes.isNotEmpty()) specificDeviceTypes.joinToString(",") else null,
            usageTypeTx = specificUsageType.value?.value,
            appsTx = specificApp.value,
            appGroupRuleId = specificAppGroup.value,
            groups = modifiedGroups,
            deviceSourceCd = specificDeviceSourceType.value
        )
        if (rule.value?.pointsRuleId != null) {
            updateRule(obj)
        } else {
            createRule(obj.copy(_method = null))
        }
    }

    private fun createRule(rule: RuleUpdateRequest) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createRuleUseCase.invoke(rule).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Rule created successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun updateRule(rule: RuleUpdateRequest) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateRuleUseCase.invoke(rule).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Rule updated successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onDelete() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteRuleUseCase.invoke(rule.value ?: Rule()).onSuccess {
                _uiEvent.emit(DefaultUiEvent.RecordDeleted("Rule deleted successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onClone() {
        _rule.value = _rule.value?.copy(pointsRuleId = null)
    }
}