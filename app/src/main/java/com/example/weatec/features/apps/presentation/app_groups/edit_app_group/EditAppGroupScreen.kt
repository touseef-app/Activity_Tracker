package com.example.weatec.features.apps.presentation.app_groups.edit_app_group

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.MinimumCharacterValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.presentation.components.DeviceCategorizationInfo
import com.example.weatec.features.apps.presentation.components.SelectableAppCard
import com.example.weatec.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.example.weatec.features.apps.presentation.select_app_dialog.SelectAppDialog
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditAppGroupScreen(
    viewModel: EditAppGroupViewModel,
    commonDataViewModel: CommonDataViewModel,
    onGroupUpdate: () -> Unit,
    onBackClick: () -> Unit,
) {
    val dataState by viewModel.dataState.collectAsState()
    val commonDataState by commonDataViewModel.dataState.collectAsState()

    val context = LocalContext.current
    val listState = rememberLazyListState()

    val showSelectAppsDialog = remember { mutableStateOf(false) }

    LaunchedEffect(commonDataState) {
        viewModel.updateDataSelection(commonDataState)
    }

    LaunchedEffect(dataState.appGroupDetail) {
        if (dataState.appGroupDetail.id != 0) {
            viewModel.updateDataSelection(commonDataState)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { dataState.updateGroupState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> { }
                    is DataState.SuccessWithMessage -> {
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                        onGroupUpdate()
                        onBackClick()
                    }
                    is DataState.Error -> {
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.appsInGroup.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }


    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.edit_app_group
            ), leftIcon = painterResource(R.drawable.ic_back), onLeftClick = {
                onBackClick()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    AppOutlinedFilledButton(
                        text = "Select Apps",
                    ) {
                        showSelectAppsDialog.value = true
                    }
                }
            })

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                FormTextField(
                    viewModel.appGroupName.value,
                    { viewModel.appGroupName.value = it },
                    label = stringResource(R.string.app_group_name),
                    validator = MinimumCharacterValidator(4, "Please enter at least 4 characters!"),
                    isFormSubmit = viewModel.validateForm.value
                )
            }

            item {
                CategorizationInfoCard(
                    viewModel,
                    commonDataState.guidelinesCategoriesList,
                    commonDataState.categoryLevelsList,
                    commonDataState.appTypesList
                )
            }

            item {
                if (viewModel.showLoader.value && viewModel.appsInGroup.value.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                }
            }

            item{
                AnimatedVisibility(
                    visible = (!viewModel.showLoader.value && viewModel.appsInGroup.value.isEmpty()),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    NoContentView(
                        "No Apps found",
                        icon = painterResource(R.drawable.ic_congregation),
                        /*actionTitle = "Reset Filters",
                        onRetry = {
                            viewModel.presetFilters()
                        }*/
                    )
                }
            }

            val apps = viewModel.appsInGroup.value
            items(apps) { item ->
                SelectableAppCard(true, item) {
                    viewModel.removeApp(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
            if (viewModel.showLoader.value && viewModel.appsInGroup.value.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                }
            }
        }

        if(PermissionsManager.canViewModule(Module.AppGroup.Update)) {
            Box(Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens))) {
                TonalButton(
                    text = "Update"
                ) {
                    viewModel.updateAppGroup()
                }
            }
        }
    }

    AnimatedVisibility(
        visible = showSelectAppsDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        SelectAppDialog(onBackClick = {
            showSelectAppsDialog.value = false
        }, onConfirm = { apps ->
            viewModel.addApps(apps)
            showSelectAppsDialog.value = false
        })
    }

    if (dataState.updateGroupState == DataState.Loading) {
        ProgressDialog()
    }
}

@Composable
private fun CategorizationInfoCard(
    viewModel: EditAppGroupViewModel,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    appCategoryLevelsList: List<AppCategoryLevel>,
    appTypesList: List<AppType>
) {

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
                        appCategoryLevelsList = appCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = true
                    )
                }
                VerticalDivider(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.padding_between_form_components)),
                    color = MaterialTheme.colorScheme.primary,
                    thickness = 0.5.dp
                )
                if (viewModel.phonesState.value != null) {
                    DeviceCategorizationInfo (
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.phones),
                        deviceState = viewModel.phonesState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhoneState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        appCategoryLevelsList = appCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enablePhonesTraffic.value,
                        checked = viewModel.enablePhonesTraffic.value,
                        checkboxLabel = "Phones Traffic",
                        onCheckedChange = {
                            viewModel.enableDisablePhonesTraffic(it)
                        }
                    )
                }
            }
        }
    }
}


