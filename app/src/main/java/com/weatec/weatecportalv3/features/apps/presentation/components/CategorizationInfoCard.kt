package com.weatec.weatecportalv3.features.apps.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel

@Composable
fun CategorizationInfoCard(
    viewModel: CategorizationInfoCardViewModel,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    refCategoryLevelsList: List<RefCategoryLevel>,
    appTypesList: List<AppType>,
    canUpdateApp: Boolean,
    forceDisable: Boolean = false
) {

    LaunchedEffect(forceDisable) {
        if (forceDisable && !canUpdateApp){
            viewModel.enablePhonesTraffic.value = false
        }
    }
    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                if (viewModel.otherDevicesState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.other_devices),
                        deviceState = viewModel.otherDevicesState.value,
                        onDeviceStateChange = {
                            viewModel.updateOtherDeviceState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        refCategoryLevelsList = refCategoryLevelsList,
                        appTypesList = appTypesList,
                        forceDisable = forceDisable,
                        enabled = canUpdateApp
                    )
                }
                VerticalDivider(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.padding_between_form_components)),
                    color = MaterialTheme.colorScheme.primary,
                    thickness = 0.5.dp
                )
                if (viewModel.phonesState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.phones),
                        deviceState = viewModel.phonesState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhoneState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        refCategoryLevelsList = refCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enablePhonesTraffic.value,
                        checked = viewModel.enablePhonesTraffic.value,
                        forceDisable = forceDisable,
                        checkboxLabel = "Phones Traffic",
                        onCheckedChange = {
                            viewModel.enableDisablePhonesTraffic(it)
                        }
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.primary,
                thickness = 0.5.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                if (viewModel.otherMDMState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.other_mdm),
                        deviceState = viewModel.otherMDMState.value,
                        onDeviceStateChange = {
                            viewModel.updateOtherMDMState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        refCategoryLevelsList = refCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enableOtherMDMTraffic.value,
                        checked = viewModel.enableOtherMDMTraffic.value,
                        forceDisable = forceDisable,
                        checkboxLabel = "Other MDM Traffic",
                        onCheckedChange = {
                            viewModel.enableDisableOtherMDMTraffic(it)
                        }
                    )
                }
                VerticalDivider(
                    modifier = Modifier
                        .padding(horizontal = 10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    thickness = 0.5.dp
                )
                if (viewModel.phonesMDMState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.phones_mdm),
                        deviceState = viewModel.phonesMDMState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhonesMDMState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        refCategoryLevelsList = refCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enablePhonesMDMTraffic.value,
                        checked = viewModel.enablePhonesMDMTraffic.value,
                        forceDisable = forceDisable,
                        checkboxLabel = "Phones MDM Traffic",
                        onCheckedChange = {
                            viewModel.enableDisablePhonesMDMTraffic(it)
                        }
                    )
                }
            }
        }
    }
}