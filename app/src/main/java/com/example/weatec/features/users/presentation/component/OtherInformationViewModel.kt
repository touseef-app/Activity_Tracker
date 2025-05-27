package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.data.api.WmrcGroupData
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class OtherInformationViewModel @Inject constructor(
    private val getGroupFilterUseCase: GetGroupFilterUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
) : ViewModel() {

    init {
        viewModelScope.launch {
            delay(100)
            getCongregationGroupsList()
        }
    }

    var otherInfo by mutableStateOf(OtherInfo())

    private var _otherInfoState = MutableStateFlow(OtherInfoState())
    val otherInfoState = _otherInfoState.asStateFlow()

    val tempDivisionList: SnapshotStateList<GroupFilterData> = mutableStateListOf()

    fun updateTempDivisionList() {
        tempDivisionList.clear()
        tempDivisionList.addAll(otherInfoState.value.congregationGroupsList.filterNot { otherInfo.temporaryDivisionAccess.contains(it) })
    }

    fun requiredFieldValidation(value : String): String?{
        return if (value.isEmpty()) {
            "Field is required"
        } else {
            null
        }
    }

    private fun getCongregationGroupsList() {
        setCongregationGroupsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getGroupFilterUseCase.invoke(
                GroupFilterRequest(activeYN = "Y","false","CONGREGATION")
            ).onSuccess {
                tempDivisionList.addAll(it)
                setCongregationGroupsState(DataState.Success, it)
            }.onFailure {
                setCongregationGroupsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    private fun setCongregationGroupsState(state: DataState, data: List<GroupFilterData>) {
        _otherInfoState.update {
            it.copy(congregationGroupsState = state, congregationGroupsList = data)
        }
    }


    fun getWmrcGroupList(id: Int) {
        if (id == -1){
            setWmrcGroupsState(DataState.Success, emptyList())
            return
        }
        setWmrcGroupsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getWmrcGroupUseCase.invoke(id).onSuccess {
                setWmrcGroupsState(DataState.Success, it)
            }.onFailure {
                setWmrcGroupsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    private fun setWmrcGroupsState(state: DataState, data: List<WmrcGroupData>) {
        _otherInfoState.update {
            it.copy(wmrcGroupState = state, wmrcGroupsList = data)
        }
    }

}

data class OtherInfo(
    val congregationGroup: GroupFilterData = GroupFilterData(),
    val temporaryDivisionAccess: List<GroupFilterData> = emptyList(),
    val wmrcGroup: WmrcGroupData? = null,
    val billableDevice: String = "",
    val autoDeviceBilling: Boolean = false,
    val note: String = "",
)

data class OtherInfoState(
    val congregationGroupsState: DataState = DataState.Loading,
    val congregationGroupsList: List<GroupFilterData> = emptyList(),

    val wmrcGroupState: DataState = DataState.Loading,
    val wmrcGroupsList: List<WmrcGroupData> = emptyList(),
)