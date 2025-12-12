package com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.MultiSelectDropDown
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NextButton
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.UrlValidator
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.add_app_group_dialog.AddAppGroupDialog
import com.weatec.weatecportalv3.features.apps.presentation.components.DeviceCategorizationInfo
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.usage_record.presentation.components.UsageRecordCard
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.collections.forEach

@Composable
fun EditAppScreen(
    viewModel: EditAppViewModel,
    commonDataViewModel: CommonDataViewModel,
    fromDrawer: Boolean = false,
    onBackClick: () -> Unit,
    onAppDelete: (App) -> Unit,
    onAppUpdate: () -> Unit,
    onSearchNewAppClick: () -> Unit
) {

    val drawerController = LocalDrawerController.current
    val dataState by viewModel.dataState.collectAsState()
    val commonDataState by commonDataViewModel.dataState.collectAsState()
    val isShowingUserAppList by viewModel.isShowingUserAppList.collectAsState()
    val isFromNewAppSearch by viewModel.isFromNewAppSearch.collectAsState()
    val context = LocalContext.current
    var showLoader by remember { mutableStateOf(true) }
    val showAddDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }
    val showUngroupDialog = remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val canDeleteApp = if (isShowingUserAppList) {
        PermissionsManager.canViewModule(Module.UsersAssignedAppList.Delete)
    } else {
        PermissionsManager.canViewModule(Module.Apps.Delete)
    }
    val canUpdateApp = if (isShowingUserAppList) {
        PermissionsManager.canViewModule(Module.UsersAssignedAppList.Update)
    } else {
        PermissionsManager.canViewModule(Module.Apps.Update)
    }
    val canGoToNextNewApp = PermissionsManager.canViewModule(Module.Apps.GoToNextNewApp)

    LaunchedEffect(commonDataState) {
        viewModel.updateDataSelection(commonDataState)
    }

    LaunchedEffect(dataState.appInfo) {
        if (dataState.appInfo.id != null) {
            viewModel.updateDataSelection(commonDataState)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> showLoader = true

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onAppUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onAppDelete(viewModel.dataState.value.appInfo)
                }

                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = if (isShowingUserAppList) R.string.edit_app_list_specific_user else {
                    if (viewModel.isNewApp) R.string.categorize_new_app else R.string.edit_app_list
                }
            ), leftIcon = painterResource(
                if (fromDrawer) R.drawable.hamburger
                else R.drawable.ic_back
            ), onLeftClick = {
                if (fromDrawer) drawerController.open()
                else onBackClick()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    if (!isShowingUserAppList && PermissionsManager.canViewModule(Module.Apps.AssignAppSpecificUser)) {
                        IconButton(
                            onClick = {
                                commonDataViewModel.getUsersForFilters()
                                viewModel.onAssignToUserClick()
                            },
                            modifier = Modifier.size(25.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_user_add),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (canDeleteApp && !viewModel.isNewApp) {
                        IconButton(
                            onClick = {
                                showDeleteDialog.value = true
                            },
                            modifier = Modifier.size(24.dp),
                            content = {
                                Image(
                                    painterResource(R.drawable.ic_trash),
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(20.dp),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                                )
                            }
                        )
//                        Image(
//                            painterResource(R.drawable.ic_trash),
//                            contentDescription = null,
//                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                            modifier = Modifier
//                                .clickable(onClick = {
//                                    showDeleteDialog.value = true
//                                }),
//                        )
                    }
                }

            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }
            if (viewModel.newAppsCount.value != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "New Apps to Categorize: ",
                            style = TextStyle(
                                color = LocalColors.current.textFieldHint,
                                fontSize = 13.sp
                            )
                        )
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ) {
                            Text("${viewModel.newAppsCount.value}")
                        }
                    }
                }
            }
            if ((viewModel.isNewApp && !isShowingUserAppList) || (!isShowingUserAppList && dataState.appInfo.appName?.isNotEmpty() == true)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {
                        if (viewModel.isNewApp && !isFromNewAppSearch) {
                            AppOutlinedFilledButton(
                                text = "Search New Apps",
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp),
                                contentPadding = PaddingValues(vertical = 0.dp, horizontal = 4.dp),
                                textStyle = TextStyle(fontSize = 12.sp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                ),
                            ) {
                                onSearchNewAppClick()
                            }
                        }

                        if (dataState.appInfo.appName?.isNotEmpty() == true && PermissionsManager.canViewModule(
                                Module.Apps.SearchForApp
                            )
                        ) {
                            AppOutlinedFilledButton(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp),
                                text = "Search For This App",
                                contentPadding = PaddingValues(vertical = 0.dp, horizontal = 4.dp),
                                textStyle = TextStyle(fontSize = 12.sp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                ),
                            ) {
                                val encodedQuery = URLEncoder.encode(
                                    dataState.appInfo.appName,
                                    StandardCharsets.UTF_8.toString()
                                )
                                val url = "https://alternativeto.net/browse/search/?q=$encodedQuery"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                        }
                    }
                }
            }

            item {
                AppInfoCard(
                    dataState.appInfo,
                    viewModel,
                    commonDataViewModel
                )
            }

            if (dataState.appInfo.id != null) {
                item {
                    AppImageCard(viewModel)
                }
            }

            item {
                UsageCountInfoCard(viewModel)
            }

            item {
                CategorizationInfoCard(
                    viewModel,
                    commonDataState.guidelinesCategoriesList,
                    commonDataState.categoryLevelsList,
                    commonDataState.appTypesList,
                    canUpdateApp
                )
            }

            if (!isShowingUserAppList && PermissionsManager.canViewModule(Module.AppGroup.List)) {
                item {
                    SameCategoryApps(
                        viewModel, commonDataState.appGroupsList,
                        onAddClick = {
                            showAddDialog.value = true
                        })
                }
            }

            item {
                ReviewerNotes(viewModel)
            }

            if (canUpdateApp) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {
                        if (!viewModel.isNewApp && !isShowingUserAppList) {
                            AppOutlinedFilledButton(
                                text = "Ungroup",
                                modifier = Modifier
                                    .weight(1f)
                            ) {
                                showUngroupDialog.value = true
                            }
                        }

                        AppFilledButton(
                            modifier = Modifier.weight(1f), text = stringResource(R.string.save)
                        ) {
                            viewModel.save()
                        }
                    }
                }
            }

            if (viewModel.isNewApp && canGoToNextNewApp) {
                item {
                    NextButton("Next New App") {
                        viewModel.skipNewApp()
                        scope.launch {
                            listState.animateScrollToItem(0)
                        }
                    }
                }
            }

            if (!viewModel.isNewApp && !isShowingUserAppList) {
                item {
                    UsageRecords(viewModel)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }
        }
    }

    AnimatedVisibility(
        visible = showAddDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AddAppGroupDialog(onBackClick = {
            showAddDialog.value = false
        }, onCreate = {
            commonDataViewModel.getAppGroupsList()
            showAddDialog.value = false
        })
    }

    if (showLoader) {
        ProgressDialog()
    }

    if (showDeleteDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showDeleteDialog.value = false
                if (isShowingUserAppList) {
                    viewModel.deleteUserAssignedApp()
                } else {
                    viewModel.deleteApp()
                }
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }

    if (showUngroupDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Yes, Ungroup",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showUngroupDialog.value = false
                viewModel.ungroup()
            },
            onCancel = {
                showUngroupDialog.value = false
            }
        )
    }

}

@Composable
private fun AppInfoCard(
    info: App,
    viewModel: EditAppViewModel,
    commonDataViewModel: CommonDataViewModel,
) {
    val dataState by commonDataViewModel.dataState.collectAsState()
    val isShowingUserAppList by viewModel.isShowingUserAppList.collectAsState()

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                info.appName ?: "",
                { },
                label = stringResource(R.string.app_name_field_title) + ":",
                isEnabled = false
            )

            FormTextField(
                info.appTitle ?: "",
                { },
                label = stringResource(R.string.app_title) + ":",
                isEnabled = false
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    info.appPlatform ?: "",
                    { },
                    label = stringResource(R.string.app_platform) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    if (info.firstSeenDate != null) formatDateString(
                        info.firstSeenDate, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else info.createdAt ?: "",
                    { },
                    label = stringResource(R.string.first_seen_date) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    if (info.modifiedDate != null) formatDateString(
                        info.modifiedDate, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                    { },
                    label = stringResource(R.string.date_modified) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    info.appPackageName ?: "",
                    { },
                    label = stringResource(R.string.app_id_playstore_listing) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isShowingUserAppList) {
                FormDropdown<User?>(
                    modifier = Modifier,
                    options = dataState.usersList,
                    selectedOption = viewModel.selectedUser.value,
                    onOptionSelected = { viewModel.selectedUser.value = it },
                    getLabel = { state -> state?.name ?: "" },
                    label = stringResource(R.string.user_name) + "*",
                    placeholder = "Select...",
                    showClearButton = viewModel.selectedUser.value != null,
                    onClearDropDown = { viewModel.selectedUser.value = null },
                    validator = null,
                    isLoading = dataState.usersListState == DataState.Loading
                )
            }

            if (!isShowingUserAppList) {
                MultiSelectDropDown<InstallerSource>(
                    minHeight = 40.dp,
                    options = viewModel.tempInstallerSourcesList,
                    selectedOptions = viewModel.selectedInstallerSources,
                    onOptionSelected = { selectedItem ->
                        viewModel.selectedInstallerSources.add(selectedItem)
                        viewModel.updateTempInstallerSourcesList()
                    },
                    onOptionRemoved = { removedItem ->
                        viewModel.selectedInstallerSources.remove(removedItem)
                        viewModel.updateTempInstallerSourcesList()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    getLabel = { it.packageName ?: "" },
                    label = "Enable/Disable Installer Source For App",
                    placeholder = "Select",
                    validator = null,
                    isEnabled = PermissionsManager.canViewModule(Module.InstallerSource.List)
                )
            }
        }
    }
}

@Composable
private fun AppImageCard(viewModel: EditAppViewModel) {

    val dataState by viewModel.dataState.collectAsState()

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .aspectRatio(2f)
            ) {
                when (dataState.appImageState) {
                    DataState.Success -> {
                        if (UrlValidator().validate(dataState.appImageUrl).isValid) {
                            SubcomposeAsyncImage(
                                model = dataState.appImageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                                loading = {
                                    ImageLoading()
                                },
                                error = {
                                    ImageError()
                                }
                            )
                        } else if (dataState.appImage != null) {
                            dataState.appImage?.asImageBitmap()?.let {
                                Image(
                                    it,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }

                    DataState.Loading -> {
                        ImageLoading()
                    }

                    else -> {
                        ImageError()
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text(
                "Loading app image",
                color = LocalColors.current.textFieldHint,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ImageError() {
    NoContentView(
        "Sorry Cannot Load Page Image",
        painterResource(R.drawable.tab_incident),
        textStyle = TextStyle(
            fontSize = 14.sp
        )
    )
}

@Composable
private fun UsageCountInfoCard(viewModel: EditAppViewModel) {

    val dataState by viewModel.dataState.collectAsState()

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Text(
                        stringResource(R.string.last_month_usage_count),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Row {
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.phones),
                            text = "${dataState.phoneEventsCount}",
                        )
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.other_devices),
                            text = "${dataState.otherDeviceEventsCount}",
                        )
                    }
                }
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.last_modified_date),
                    text = if (dataState.appInfo.modifiedDate != null) formatDateString(
                        input = dataState.appInfo.modifiedDate!!,
                        inputFormat = "yyyy-MM-dd'T'HH:mm:ss",
                        outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                )
            }
        }
    }
}

@Composable
private fun CategorizationInfoCard(
    viewModel: EditAppViewModel,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    refCategoryLevelsList: List<RefCategoryLevel>,
    appTypesList: List<AppType>,
    canUpdateApp: Boolean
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
                        refCategoryLevelsList = refCategoryLevelsList,
                        appTypesList = appTypesList,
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

@Composable
private fun ReviewerNotes(viewModel: EditAppViewModel) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Reviewer Notes", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

            }
            FormTextField(
                viewModel.reviewerNotes.value,
                { viewModel.reviewerNotes.value = it },
                height = 80.dp,
                multiLine = true,
            )
        }
    }
}

@Composable
private fun SameCategoryApps(
    viewModel: EditAppViewModel, appGroupsList: List<AppGroup>,
    onAddClick: () -> Unit
) {
    val dataState by viewModel.dataState.collectAsState()
    val selectedAppGroup by viewModel.selectedAppGroup.collectAsState()

    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                FormDropdown<AppGroup>(
                    modifier = Modifier.weight(1f),
                    options = appGroupsList,
                    selectedOption = selectedAppGroup,
                    onOptionSelected = { viewModel.selectAppGroup(it) },
                    getLabel = { state -> state.name ?: "" },
                    label = stringResource(R.string.app_group_name),
                    placeholder = "Select...",
                    showClearButton = selectedAppGroup != null,
                    onClearDropDown = { viewModel.selectAppGroup(null) },
                    validator = null,
                )
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = {
                        onAddClick()
                    }, modifier = Modifier.size(30.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "App Group List", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = LocalColors.current.dialogColor
                    )
                )

            }
            when (dataState.sameCategoryAppsListState) {

                DataState.Loading ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }

                DataState.NoDataFound ->
                    NoContentView("No Apps Found", null)

                DataState.Success ->
                    dataState.sameCategoryAppsList.forEach { app ->
                        SameCategoryAppInfo(
                            app,
                            viewModel.selectedSameCategoryApps.contains(app),
                            {
                                if (viewModel.selectedSameCategoryApps.contains(app)) {
                                    viewModel.selectedSameCategoryApps.remove(app)
                                } else {
                                    viewModel.selectedSameCategoryApps.add(app)
                                }
                            }
                        )
                    }

                else -> {}
            }
        }
    }
}

@Composable
private fun SameCategoryAppInfo(app: App, checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
//        AppCheckbox(
//            checked = checked,
//            onCheckedChange = onCheckedChange,
//            labelStyle = TextStyle(
//                fontSize = 8.sp,
//                color = MaterialTheme.colorScheme.onSurface
//            ),
//            size = 15.dp,
//        )
        CustomElevatedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.app_name_field_title),
                    text = app.appName ?: "N/A",
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                ) {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.app_platform),
                        text = app.appPlatform ?: "N/A",
                    )
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.app_package_name),
                        text = app.appPackageName ?: "N/A",
                    )
                }
            }
        }
    }
}

@Composable
private fun UsageRecords(
    viewModel: EditAppViewModel
) {
    val dataState by viewModel.dataState.collectAsState()
    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${if (dataState.appEventsList.isEmpty()) 5 else dataState.appEventsList.size} Usage Of App(s) ${dataState.appInfo.appName} Control within 30 days",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = LocalColors.current.dialogColor
                    )
                )
            }
            when (dataState.appEventsState) {

                DataState.Loading ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }

                DataState.NoDataFound ->
                    NoContentView("No Usage Found", null)

                DataState.Success -> {
                    dataState.appEventsList.forEach { event ->
                        UsageRecordCard(event, {})
                    }
                    if (dataState.appEventsList.size == 5) {
                        AppOutlinedFilledButton(
                            text = stringResource(R.string.more_app_usage),
                        ) {
                            viewModel.getAppEvents(30)
                        }
                    }
                }

                else -> {}
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    WeatecTheme {
//        val savedStateHandle = SavedStateHandle(mapOf("route" to EditApp(id = 5)))
//        EditAppScreen(
//            EditAppViewModel(
//                savedStateHandle = savedStateHandle,
//                getAppDetailsUseCase = GetAppDetailsUseCase(
//                    AppsRepositoryImpl(
//                        LocalContext.current,
//                        AppsServiceStub()
//                    )
//                ),
//                getAppGroupsUseCase = GetAllAppGroupsUseCase(
//                    AppsRepositoryImpl(
//                        LocalContext.current,
//                        AppsServiceStub()
//                    )
//                ),
//                getInstallerSourcesUseCase = GetInstallerSourcesUseCase(
//                    AppsRepositoryImpl(
//                        LocalContext.current,
//                        AppsServiceStub()
//                    )
//                )
//            ),
//            onBackClick = {}
//        )
//    }
//}