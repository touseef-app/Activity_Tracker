package com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import coil.compose.SubcomposeAsyncImage
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.AppTextField
import com.weatec.weatecportalv3.core.presentation.AppUnderlineButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.ImageError
import com.weatec.weatecportalv3.core.presentation.ImageLoading
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.LoadingRecordsView
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NextButton
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.FlagColor
import com.weatec.weatecportalv3.core.utils.UrlValidator
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.AppCommonDataViewModel
import com.weatec.weatecportalv3.features.dashboard.presentation.dashboard_comments_screen.CommentCard
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.incidents.di.IncidentUsageInfoViewModelFactoryEntryPoint
import com.weatec.weatecportalv3.features.incidents.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.UsageInfoDialog
import com.weatec.weatecportalv3.features.incidents.presentation.adjust_score_dialog.AdjustScoreDialog
import com.weatec.weatecportalv3.features.incidents.presentation.adjust_score_dialog.AdjustScoreViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.components.EventCard
import com.weatec.weatecportalv3.features.incidents.presentation.components.IncidentLogCard
import com.weatec.weatecportalv3.features.incidents.presentation.components.getDeviceIcon
import com.weatec.weatecportalv3.features.incidents.presentation.preset_comments.MyPresetCommentsDialog
import com.weatec.weatecportalv3.features.incidents.presentation.preset_comments.PresetCommentsViewModel
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventLogsDialog
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventUsageInfoDialog
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventUsageInfoViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class OpenedIncidentInfo(
    val incidentId: Int?,
    val commentId: Int?
)

@Composable
fun IncidentDetailsScreen(
    viewModel: IncidentDetailsViewModel = hiltViewModel(),
    presetCommentsViewModel: PresetCommentsViewModel = hiltViewModel(),
    logsViewModel: IncidentLogsViewModel = hiltViewModel(),
    adjustScoreViewModel: AdjustScoreViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
    appCommonDataViewModel: AppCommonDataViewModel,
    onUserClick: (Int) -> Unit,
    onDeviceClick: (Int) -> Unit,
    onBackClick: () -> Unit = {},
    onNextIncidentClick: suspend (OpenedIncidentInfo) -> OpenedIncidentInfo? = { null },
) {

    val commonDataState by appCommonDataViewModel.dataState.collectAsState()
    val dataState by viewModel.dataState.collectAsState()
    val adjustScoreDataState by adjustScoreViewModel.dataState.collectAsState()
    var showLoader by remember { mutableStateOf(false) }
    val tintColor = LocalColors.current.textFieldHint
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val showCombineSystemIncidentsDialog = remember { mutableStateOf(false) }
    val showCombineIncidentsDialog = remember { mutableStateOf(false) }
    val showDeviceUsageDialog = remember { mutableStateOf(false) }
    val showInfoDialog = remember { mutableStateOf<EventUsageInfoViewModel?>(null) }
    val showEventLogsDialog = remember { mutableStateOf<EventUsageInfoViewModel?>(null) }
    val showPresetCommentsDialog = remember { mutableStateOf(false) }
    val showAdjustScoreDialog = remember { mutableStateOf(false) }
    val showAppInfoDialog = remember { mutableStateOf(false) }

    val canSendMailToRecipients = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.SendMailToRecipients)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.SendMailToRecipients)
    }
    val canUpdateStatus = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.UpdateStatus)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.UpdateStatus)
    }
    val canSave = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.Save)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.Save)
    }
    val canUpdateScore = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.UpdateIncidentScore)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.UpdateIncidentScore)
    }
    val canCreateCommentPreset = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.CreateCommentPreset)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.CreateCommentPreset)
    }
//    val canAddComment = if (viewModel.userId != null) {
//        PermissionsManager.canViewModule(Module.MyIncidents.AddComments)
//    } else {
//        PermissionsManager.canViewModule(Module.LocalIncidents.AddComments)
//    }
    val canViewComment = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.ViewComments)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.ViewComments)
    }
    val canUpdateComment = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.UpdateComments)
    } else {
        PermissionsManager.canViewModule(Module.LocalIncidents.UpdateComments)
    }
    val canCombineIncidents = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.CombineIncidents)
    } else {
        PermissionsManager.canViewModule(
            Module.LocalIncidents.CombineIncidents
        )
    }
    val canCombineSystemIncidents = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.CombineSystemIncidents)
    } else {
        PermissionsManager.canViewModule(
            Module.LocalIncidents.CombineSystemIncidents
        )
    }
    val canViewIncidentLogs = if (viewModel.userId != null) {
        PermissionsManager.canViewModule(Module.MyIncidents.ViewLogs)
    } else {
        PermissionsManager.canViewModule(
            Module.LocalIncidents.ViewLogs
        )
    }

    val factory = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext, IncidentUsageInfoViewModelFactoryEntryPoint::class.java
        ).incidentUsageInfoViewModelFactory()
    }

    LaunchedEffect(commonDataState) {
        viewModel.updateDataSelection(commonDataState)
    }

    LaunchedEffect(dataState.incidentApp) {
        if (dataState.incidentApp != null) {
            viewModel.updateDataSelection(commonDataState)
        }
    }

    LaunchedEffect(adjustScoreDataState.statusesList) {
        viewModel.updateStatusesList(adjustScoreDataState.statusesList)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    showLoader = true
                }

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    val next = onNextIncidentClick(
                        OpenedIncidentInfo(
                            dataState.incident.incidentId,
                            viewModel.fromCommentId
                        )
                    )
                    if (next != null) {
                        logsViewModel.resetList()
                        viewModel.loadIncident(next.incidentId ?: 0, next.commentId)
                    }
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.incident_details), onLeftClick = {
            onBackClick()
        }, rightView = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                NextButton("Next Incident") {
                    coroutineScope.launch {
                        showLoader = true
                        val next = onNextIncidentClick(
                            OpenedIncidentInfo(
                                dataState.incident.incidentId,
                                viewModel.fromCommentId
                            )
                        )
                        if (next != null) {
                            logsViewModel.resetList()
                            viewModel.loadIncident(next.incidentId ?: 0, next.commentId)
                        }
                        showLoader = false
                    }
                }
            }
        })

        if (showLoader && dataState.incident.incidentId == null) {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                Loader()
            }
        }
        if( dataState.hasAccessError != null){
            NoAccessView(message = "${dataState.hasAccessError}")
        }
        else if (dataState.incident.incidentId != null) {

            val viewModelMap = remember { mutableStateMapOf<String, EventUsageInfoViewModel>() }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item {}

                item {
                    IncidentImage(
                        viewModel,
                        tintColor,
                        showAppInfoDialog,
                        showDeviceUsageDialog = showDeviceUsageDialog,
                        showCombineIncidentsDialog = showCombineIncidentsDialog,
                        showCombineSystemIncidentsDialog = showCombineSystemIncidentsDialog,
                        canCombineIncidents,
                        canCombineSystemIncidents
                    )
                }

                item {
                    IncidentInfoCard(dataState.incident, tintColor, commonDataViewModel, onDeviceClick = onDeviceClick, onUserClick = onUserClick)
                }

                item {
                    IncidentDescription(dataState.incident, tintColor)
                }

                items(dataState.events) { event ->

                    val viewModel = viewModelMap.getOrPut(event.eventId.toString()) {
                        val store = ViewModelStore()
                        val provider = ViewModelProvider(store, object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST") return factory.create(event) as T
                            }
                        })
                        provider[EventUsageInfoViewModel::class.java]
                    }

                    EventCard(
                        viewModel,
                        tintColor = tintColor,
                        showEventLogs = true,
                        onEventLogsClick = { showEventLogsDialog.value = it },
                        onEventClick = { showInfoDialog.value = it })
                }

                if (canViewIncidentLogs) {
                    item {
                        LogsView(
                            viewModel,
                            logsViewModel,
                            tintColor = tintColor,
                        )
                    }
                }

                if (canViewComment) {
                    item {
                        CommentsView(
                            viewModel,
                            presetCommentsViewModel,
                            {
                                showPresetCommentsDialog.value = true
                            },
                            tintColor = tintColor,
                            canCreateCommentPreset = canCreateCommentPreset,
                            canUpdateComment = canUpdateComment
                        )
                    }
                }

                item {
                    ActionsView(
                        canSendMailToRecipients = canSendMailToRecipients,
                        canUpdateStatus = canUpdateStatus,
                        canSave = canSave,
                        canUpdateScore = canUpdateScore,
                        viewModel,
                        tintColor,
                        onAdjustScore = {
                            showAdjustScoreDialog.value = true
                        })
                }

                item {}
            }
        } else if (!showLoader && viewModel.incidentNotFound.value) {
            Text(
                "Incident not found", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens))
            )
        }

    }

    if (showLoader && dataState.incident.incidentId != null) {
        ProgressDialog()
    }

    AnimatedVisibility(
        visible = showInfoDialog.value != null, enter = fadeIn(), exit = fadeOut()
    ) {
        val vm = showInfoDialog.value
        if (vm != null) {
            EventUsageInfoDialog(
                vm,
                image = dataState.appImage,
                imageTitle = viewModel.bitmapTitle.value,
                imageDescription = viewModel.bitmapDescription.value
            ) {
                showInfoDialog.value = null
            }
        }
    }

    AnimatedVisibility(
        visible = showEventLogsDialog.value != null, enter = fadeIn(), exit = fadeOut()
    ) {
        val vm = showEventLogsDialog.value
        if (vm != null) {
            EventLogsDialog(
                vm
            ) {
                showEventLogsDialog.value = null
            }
        }
    }

    AnimatedVisibility(
        visible = showPresetCommentsDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        MyPresetCommentsDialog(viewModel = presetCommentsViewModel, onPickedComment = {
            viewModel.newComment.value = it
            showPresetCommentsDialog.value = false
        }, onBackClick = {
            showPresetCommentsDialog.value = false
        })
    }

    AnimatedVisibility(
        visible = showAdjustScoreDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AdjustScoreDialog(
            viewModel = adjustScoreViewModel,
            dialogLabel = stringResource(R.string.change_incident_score),
            incident = dataState.incident,
            onBackClick = {
                showAdjustScoreDialog.value = false
            },
            onUpdate = {
                showAdjustScoreDialog.value = false
                logsViewModel.resetList()
                viewModel.loadIncident(dataState.incident.incidentId ?: 0, viewModel.fromCommentId)
            })
    }

    AnimatedVisibility(
        visible = showAppInfoDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        if (dataState.incidentApp != null) {
            AppInfoDialog(
                viewModel.categorizationInfoCardViewModel,
                commonDataState.guidelinesCategoriesList,
                commonDataState.categoryLevelsList,
                commonDataState.appTypesList,
                dataState.incidentApp!!,
                image = dataState.appImage,
                imageTitle = viewModel.bitmapTitle.value,
                imageDescription = viewModel.bitmapDescription.value
            ) {
                showAppInfoDialog.value = false
            }
        } else {
            UsageInfoDialog(
                dialogLabel = "Usage Info",
                rulesState = DataState.NoDataFound,
                rulesList = emptyList(),
                categoryState = DataState.NoDataFound,
                categoriesList = emptyList(),
                event = Event(createdAt = dataState.incident.createdAt),
                image = dataState.appImage,
                imageTitle = viewModel.bitmapTitle.value,
                imageDescription = viewModel.bitmapDescription.value,
                onBackClick = {
                    showAppInfoDialog.value = false
                }
            )
        }
    }

    AnimatedVisibility(
        visible = showDeviceUsageDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        DeviceUsageDialog(
            deviceId = dataState.incident.deviceCD ?: "",
            eventDate = dataState.incident.createdAt ?: ""
        ) {
            showDeviceUsageDialog.value = false
        }
    }

    AnimatedVisibility(
        visible = showCombineIncidentsDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        CombineIncidentsDialog(
            stringResource(R.string.combine_incidents),
            isLoading = dataState.combineIncidentsState == DataState.Loading,
            incidents = dataState.combineIncidents,
            {
                showCombineIncidentsDialog.value = false
            },
            commonDataViewModel = commonDataViewModel,
            onSaveClick = {
                viewModel.combineSelectedIncidents(it) {
                    showCombineIncidentsDialog.value = false
                    viewModel.loadIncidentsToCombine()
                    viewModel.reloadComments()
                    logsViewModel.resetList()
                    AppToast.makeText(context, "Incidents Combined Successfully", Toast.LENGTH_LONG)
                        .show()
                }
            })
    }

    AnimatedVisibility(
        visible = showCombineSystemIncidentsDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        LaunchedEffect(showCombineSystemIncidentsDialog) {
            if (showCombineSystemIncidentsDialog.value) {
                viewModel.loadSystemIncidentsToCombine()
            }
        }
        CombineIncidentsDialog(
            stringResource(R.string.combine_system_incidents),
            isLoading = dataState.combineSystemIncidentsState == DataState.Loading,
            incidents = dataState.combineSystemIncidents,
            {
                showCombineSystemIncidentsDialog.value = false
            },
            commonDataViewModel = commonDataViewModel,
            onSaveClick = {
                viewModel.combineSelectedIncidents(it) {
                    showCombineSystemIncidentsDialog.value = false
                    viewModel.loadSystemIncidentsToCombine()
                    viewModel.reloadComments()
                    logsViewModel.resetList()
                    AppToast.makeText(context, "Incidents Combined Successfully", Toast.LENGTH_LONG)
                        .show()
                }
            })
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActionsView(
    canSendMailToRecipients: Boolean,
    canUpdateStatus: Boolean,
    canSave: Boolean,
    canUpdateScore: Boolean,
    viewModel: IncidentDetailsViewModel,
    tintColor: Color,
    onAdjustScore: () -> Unit
) {

    val titleStyle = TextStyle(
        fontFamily = primaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = tintColor
    )
    val dataState by viewModel.dataState.collectAsState()
//    val presetCommentsDataState by presetCommentsViewModel.dataState.collectAsState()

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            if (canSendMailToRecipients && dataState.incident.userId != null) {
                Text(
                    "Select Recipient", style = titleStyle
                )

                val recipients = dataState.contacts.keys

                recipients.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            AppCheckbox(
                                viewModel.selectedContactRecipients.contains(dataState.contacts[item]?.contactLinkId),
                                onCheckedChange = { check ->
                                    if (check) {
                                        viewModel.selectedContactRecipients.add(dataState.contacts[item]?.contactLinkId)
                                    } else {
                                        viewModel.selectedContactRecipients.remove(dataState.contacts[item]?.contactLinkId)
                                    }
                                },
                                enabled = dataState.contacts[item]?.contactLinkId != null,
                                label = "Email To " + item.displayName.replace("*", ""),
//                                label = "Email To " + item.apiName.lowercase().replace("_", " ")
//                                    .split(" ").joinToString(" ") { word ->
//                                        word.replaceFirstChar { if (it.isLowerCase()) it.titlecaseChar() else it }
//                                    },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = tintColor,
                                    uncheckedColor = tintColor,
                                    disabledUncheckedColor = tintColor.copy(alpha = 0.5f),
                                ),
                                labelStyle = TextStyle(
                                    fontWeight = FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                AppCheckbox(
                    viewModel.includeAttachment.value,
                    onCheckedChange = { viewModel.includeAttachment.value = it },
                    label = "Include Incident Report",
                    colors = CheckboxDefaults.colors(
                        checkedColor = tintColor,
                        uncheckedColor = tintColor,
                    ),
                    labelStyle = TextStyle(
                        fontWeight = FontWeight.Normal
                    ),
                )
//                Spacer(modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_horizontal_buttons)))
            }

            if (canUpdateStatus) {
                Text(
                    "Send and save by selecting a status button", style = titleStyle
                )
            }

            FlowRow(
                modifier = Modifier,
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                if (canUpdateStatus) {
                    SaveButton(viewModel, onOptionSelection = {
                        viewModel.saveIncident(it)
                    })
                }
                if (canUpdateScore) {
                    AppOutlinedFilledButton(
                        text = stringResource(R.string.adjust_Score),
                        modifier = Modifier.weight(1f)
                    ) {
                        onAdjustScore()
                    }
                }
                if (!canUpdateStatus && canSave) {
                    AppFilledButton(
                        text = stringResource(R.string.save),
                        modifier = Modifier.weight(1f)
                    ) {
                        viewModel.saveComment(viewModel.newComment.value)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowScope.SaveButton(
    viewModel: IncidentDetailsViewModel, onOptionSelection: (IncidentStatus) -> Unit
) {
    val dataState by viewModel.dataState.collectAsState()
    val options = dataState.statusesList
    val screenWidthDp = LocalWindowInfo.current.containerDpSize.width

    options.forEach { option ->
        AppOutlinedFilledButton(
            modifier = Modifier.weight(1f),
            text = option.displayName,
            contentPadding = PaddingValues(
                horizontal = 2.dp,
                vertical = ButtonDefaults.ContentPadding.calculateTopPadding()
            ),
            textStyle = if (screenWidthDp <= 360.dp) {  TextStyle(
                fontSize = 14.sp
            ) } else null
        )
        {
            onOptionSelection(option)
        }
    }
}
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun SaveButton(
//    viewModel: IncidentDetailsViewModel, onOptionSelection: (IncidentStatus) -> Unit
//) {
//
//    val dataState by viewModel.dataState.collectAsState()
//
//    var expanded by remember { mutableStateOf(false) }
//    val options = dataState.statusesList
//
//    ExposedDropdownMenuBox(
//        expanded = expanded, onExpandedChange = { expanded = !expanded }) {
//        TonalButton(
//            text = stringResource(R.string.send_and_save),
//            contentPadding = PaddingValues(2.dp),
//            icon = {
//                Icon(
//                    Icons.Default.ArrowDropDown,
//                    modifier = Modifier.size(24.dp),
//                    contentDescription = "drawable_icons",
//                    tint = Color.White
//                )
//            },
//            iconAlignment = Alignment.CenterEnd,
//            onClick = { },
//            modifier = Modifier
//                .menuAnchor(MenuAnchorType.PrimaryEditable)
//                .height(dimensionResource(id = R.dimen.button_large_height)),
//        )
//
//        ExposedDropdownMenu(
//            expanded = expanded,
//            onDismissRequest = { expanded = false },
//            containerColor = MaterialTheme.colorScheme.secondaryContainer,
//        ) {
//            options.forEach { option ->
//                DropdownMenuItem(text = { Text(option.displayName) }, onClick = {
//                    onOptionSelection(option)
//                    expanded = false
//                })
//            }
//        }
//    }
//}

@Composable
private fun IncidentImage(
    viewModel: IncidentDetailsViewModel,
    tintColor: Color,
    showPreview: MutableState<Boolean>,
    showDeviceUsageDialog: MutableState<Boolean>,
    showCombineIncidentsDialog: MutableState<Boolean>,
    showCombineSystemIncidentsDialog: MutableState<Boolean>,
    canCombineIncidents: Boolean,
    canCombineSystemIncidents: Boolean,
) {

    val dataState by viewModel.dataState.collectAsState()
//    val name = dataState.incident.name ?: ""
    val score: Double = dataState.incident.score?.toDoubleOrNull() ?: 0.0
//    val url: String? = when {
//        dataState.incidentAppState == DataState.Idle -> null
//
//        dataState.incidentApp != null -> "https://play.google.com/store/apps/details?id=${dataState.incidentApp!!.appPackageName}"
//
//        dataState.incidentAppState == DataState.Success -> if (UrlValidator().validate(name).isValid) {
//            name
//        } else {
//            "https://www.google.com/search?q=${
//                URLEncoder.encode(name, StandardCharsets.UTF_8.toString())
//            }"
//        }
//
//        else -> null
//    }
    val hideImage = remember { mutableStateOf(false) }

    CustomElevatedCard {
        Column(
            modifier = Modifier.fillMaxWidth()
//                .padding(dimensionResource(R.dimen.padding_cards_content))
            ,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Box(
                modifier = Modifier
                    .clickable(onClick = {
                        if (!hideImage.value) {
                            showPreview.value = true
                        }
                    })
            ) {
                if (score <= 900) {
//                    if (!name.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .aspectRatio(2f), contentAlignment = Alignment.TopEnd
                    ) {
                        if (!hideImage.value) {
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
//                            val bitmap = viewModel.bitmap.value
//                            if (bitmap != null) {
//                                Image(
//                                    bitmap = bitmap.asImageBitmap(),
//                                    contentDescription = null,
//                                    modifier = Modifier
//                                        .fillMaxSize()
//                                        .clickable(onClick = {
//                                            showPreview.value = true
//                                        }),
//                                    contentScale = ContentScale.Crop,
//                                    alignment = Alignment.TopStart,
////                                    contentScale = ContentScale.FillWidth
//                                )
//                            } else if (url != null) {
//                                WebViewScreenshot(url) { bitmap, title, description ->
//                                    viewModel.bitmap.value = bitmap
//                                    viewModel.bitmapTitle.value = title
//                                    viewModel.bitmapDescription.value = description
//                                }
//                            }
                        } else {
                            NoContentView(
                                "image hidden",
                                painterResource(R.drawable.ic_no_image),
                                textStyle = TextStyle(
                                    fontSize = 14.sp
                                )
                            )
                        }
                        Box(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content))
                        ) {
                            AppFilledButton(
                                text = if (hideImage.value) "show" else "hide",
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .height(30.dp)
                                    .alpha(0.9f),
                            ) {
                                hideImage.value = !hideImage.value
                            }
                        }
                    }
//                    } else if (name.isEmpty()) {
//                        NoContentView(
//                            "no image available",
//                            painterResource(R.drawable.ic_no_image),
//                            textStyle = TextStyle(
//                                fontSize = 14.sp
//                            )
//                        )
//                    }
                } else {
                    NoContentView(
                        "Image blocked Due To High Score",
                        painterResource(R.drawable.ic_alert),
                        textStyle = TextStyle(
                            fontSize = 14.sp
                        )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                    .padding(bottom = dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_4))
            ) {
                if (viewModel.bitmapTitle.value != null) {
                    Text(
                        viewModel.bitmapTitle.value ?: "", style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                if (viewModel.bitmapDescription.value != null && viewModel.bitmapDescription.value!!.isNotEmpty()) {
                    Text(
                        viewModel.bitmapDescription.value ?: "", style = TextStyle(
                            fontFamily = primaryFontFamily, fontSize = 16.sp, color = tintColor
                        )
                    )
                }

                Text("")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AppUnderlineButton(
                        text = stringResource(R.string.device_usage),
                        style = TextStyle(fontSize = 14.sp, color = tintColor)
                    ) {
                        showDeviceUsageDialog.value = true
                    }
                    if (canCombineSystemIncidents) {
                        AppUnderlineButton(
                            text = stringResource(R.string.combine_system_incidents),
                            style = TextStyle(fontSize = 14.sp, color = tintColor)
                        ) {
                            showCombineSystemIncidentsDialog.value = true
                        }
                    }
                }

                if (canCombineIncidents) {
                    AppUnderlineButton(
                        text = stringResource(R.string.combine_incidents) + " (${if (dataState.combineIncidentsState == DataState.Loading) "?" else dataState.combineIncidents.size})",
                        style = TextStyle(fontSize = 14.sp, color = tintColor)
                    ) {
                        showCombineIncidentsDialog.value = true
                    }
                }
            }
        }

    }
}

@Composable
private fun IncidentInfoCard(
    incident: Incident,
    tintColor: Color,
    commonDataViewModel: CommonDataViewModel,
    onUserClick: (Int) -> Unit = {},
    onDeviceClick: (Int) -> Unit = {},
) {
    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.incidentId.toString(),
                    painterResource(R.drawable.comment_id),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = if (incident.createdAt != null) formatDateString(
                        incident.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "N/A",
                    icon = painterResource(R.drawable.ic_clock),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f)
                        .clickable(
                            onClick = {
                                incident.userId?.let { userId ->
                                    onUserClick(userId)
                                }
                            }
                        ),
                    incident.userName ?: "",
                    painterResource(R.drawable.ic_name),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f)
                        .clickable(
                            onClick = {
                                incident.deviceId?.let { deviceId ->
                                    onDeviceClick(deviceId)
                                }
                            }
                        ),
                    text = incident.deviceName ?: "",
//                    icon = painterResource(R.drawable.tab_devices),
                    painterResource(getDeviceIcon(incident, commonDataViewModel.devicesList.value))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
//                IconAndTextRow(
//                    modifier = Modifier.weight(1f),
//                    incident.wwmrcDivision ?: "",
//                    painterResource(R.drawable.ic_congregation),
//                )
                if (incident.score != null) {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = incident.score!!,
                        icon = painterResource(id = R.drawable.ic_flag),
                        tint = FlagColor.Companion.fromString(incident.refLevelDisplayCd)?.color
                            ?: Color.Red,
                    )
                }
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.statusDescription ?: incident.status ?: "",
                    icon = painterResource(R.drawable.ic_info),
                )
            }
        }

    }
}

@Composable
private fun IncidentDescription(incident: Incident, tintColor: Color) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.incident) + ":",
                text = incident.name ?: "N/A",
                textStyle = TextStyle(
                    fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                )
            )

            var isOverflow by remember { mutableStateOf(false) }
            var isExpanded by remember { mutableStateOf(false) }
            Column {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.description) + ":",
                    text = incident.description ?: "N/A",
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    ),
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                    onTextOverflow = {
                        isOverflow = true
                    }
                )
                if (isOverflow || isExpanded) {
                    Text(
                        text = if (isExpanded) stringResource(R.string.show_less) else stringResource(
                            R.string.read_more
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 12.sp,
                        ),
                        modifier = Modifier
                            .clickable { isExpanded = !isExpanded }
                            .padding(top = 4.dp)
                    )
                }
            }

//            HeadingWithText(
//                modifier = Modifier,
//                headingText = stringResource(R.string.date) + ":",
//                text = if (incident.createdAt != null) formatDateString(
//                    incident.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
//                ) else "N/A",
//                textStyle = TextStyle(
//                    fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
//                )
//            )

        }
    }
}

@Composable
private fun LogsView(
    viewModel: IncidentDetailsViewModel,
    logsViewModel: IncidentLogsViewModel,
    tintColor: Color
) {
    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
    val dataState by logsViewModel.dataState.collectAsState()

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd
        ) {
            AppOutlinedFilledButton(
                text = stringResource(R.string.view_logs),
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineLarge.merge(
                    color = tintColor
                ),
                border = BorderStroke(
                    width = 2.dp,
                    color = tintColor,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = tintColor,
                    containerColor = Color.Transparent,
                )
            ) {
                expanded = !expanded
                if (expanded) {
                    if (dataState.logsState == DataState.Idle) {
                        logsViewModel.resetList(
                            viewModel.dataState.value.incident.incidentId,
                            pagination = false
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    expanded = !expanded
                }, modifier = Modifier
                    .padding(end = 8.dp)
                    .width(30.dp)
            ) {
                Icon(
                    icon, contentDescription = null, tint = tintColor
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                when (dataState.logsState) {
                    DataState.Loading -> LoadingRecordsView(Modifier.padding(12.dp))

                    DataState.Success -> if (dataState.logs.isEmpty()) {
                        EmptyRecordsView(Modifier.padding(12.dp))
                    } else {
                        dataState.logs.forEachIndexed { index, item ->
                            IncidentLogCard(item)
                        }
                    }

                    else -> {}
                }

            }
        }
    }
}

@Composable
private fun CommentsView(
    viewModel: IncidentDetailsViewModel,
    presetCommentsViewModel: PresetCommentsViewModel,
    onPresetCommentsClick: () -> Unit = {},
    canCreateCommentPreset: Boolean,
    canUpdateComment: Boolean,
    tintColor: Color
) {

    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
    val dataState by viewModel.dataState.collectAsState()

    val titleStyle = TextStyle(
        fontFamily = primaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = tintColor
    )

    val presetCommentsDataState by presetCommentsViewModel.dataState.collectAsState()


    LaunchedEffect(Unit) {
        viewModel.getComments()
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd
        ) {
            AppOutlinedFilledButton(
                text = stringResource(R.string.view_comments) + if (dataState.comments.isNotEmpty()) " (${dataState.comments.size})" else "",
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineLarge.merge(
                    color = tintColor
                ),
                border = BorderStroke(
                    width = 2.dp,
                    color = tintColor,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = tintColor,
                    containerColor = Color.Transparent,
                )
            ) {
                expanded = !expanded
            }

            IconButton(
                onClick = {
                    expanded = !expanded
                }, modifier = Modifier
                    .padding(end = 8.dp)
                    .width(30.dp)
            ) {
                Icon(
                    icon, contentDescription = null, tint = tintColor
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                when (dataState.commentsState) {
                    DataState.Loading -> LoadingRecordsView(Modifier.padding(12.dp))

                    DataState.Success -> if (dataState.comments.isEmpty()) {
                        EmptyRecordsView(Modifier.padding(12.dp))
                    } else {
                        dataState.comments.forEachIndexed { index, item ->
                            CommentCard(item)
                        }
                    }

                    else -> {}
                }

                if (canUpdateComment) {
                    CustomElevatedCard {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Enter Comment", style = titleStyle
                                )

                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(
                                            R.dimen.padding_between_form_components
                                        )
                                    )
                                ) {
                                    AppTextField(
                                        viewModel.newComment.value,
                                        { viewModel.newComment.value = it },
                                        height = 80.dp,
                                        multiLine = true,
                                        borderColor = tintColor,
                                        textStyle = TextStyle(
                                            fontSize = 12.sp, color = tintColor
                                        ),
//                        modifier = Modifier.weight(1f)
                                    )

                                    if (canCreateCommentPreset) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                modifier = Modifier,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                presetCommentsDataState.presetComments.take(4)
                                                    .forEachIndexed { index, item ->
                                                        AppOutlinedFilledButton(
                                                            text = (index + 1).toString(),
                                                            modifier = Modifier.size(30.dp),
                                                            contentPadding = PaddingValues(
                                                                vertical = 0.dp,
                                                                horizontal = 8.dp
                                                            ),
                                                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                                                color = tintColor
                                                            ),
                                                            colors = ButtonDefaults.outlinedButtonColors(
                                                                contentColor = tintColor,
                                                                containerColor = Color.Transparent,
                                                            ),
                                                            border = BorderStroke(
                                                                width = 1.dp,
                                                                color = tintColor,
                                                            )
                                                        ) {
                                                            viewModel.newComment.value =
                                                                item.comment ?: ""
                                                        }
                                                    }

                                                OutlinedButton(
                                                    modifier = Modifier.size(30.dp),
                                                    onClick = {
                                                        onPresetCommentsClick()
                                                    },
                                                    shape = RoundedCornerShape(
                                                        dimensionResource(
                                                            R.dimen.padding_8
                                                        )
                                                    ),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        contentColor = tintColor,
                                                        containerColor = Color.Transparent,
                                                    ),
                                                    contentPadding = PaddingValues(0.dp),
                                                    content = {
                                                        Icon(
                                                            painterResource(R.drawable.ic_filter_2),
                                                            contentDescription = null,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    })
                                            }
                                        }
                                    }
                                }
//                                Column(
//                                    modifier = Modifier,
//                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
//                                ) {
//                                    Button(
//                                        colors = ButtonDefaults.buttonColors(
//                                            containerColor = Color.Transparent,
//                                            contentColor = tintColor
//                                        ),
//                                        contentPadding = PaddingValues(vertical = 0.dp),
//                                        onClick = {
//                                            if (!viewModel.newComment.value.isEmpty()) {
//                                                viewModel.saveComment(viewModel.newComment.value)
//                                            }
//                                        }) {
//                                        Column(
//                                            horizontalAlignment = Alignment.CenterHorizontally
//                                        ) {
//                                            Icon(
//                                                Icons.AutoMirrored.Default.Send,
//                                                contentDescription = null,
//                                            )
//                                            Text(
//                                                "save", style = MaterialTheme.typography.labelSmall
//                                            )
//                                        }
//                                    }
//                                    if (canCreateCommentPreset) {
//                                        Spacer(modifier = Modifier.height(30.dp))
//                                    }
//                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/*@Composable
private fun EventCard(
    viewModel: EventUsageInfoViewModel,
    tintColor: Color,
    onEventLogsClick: (EventUsageInfoViewModel) -> Unit,
    onEventClick: (EventUsageInfoViewModel) -> Unit
) {

    val dataState by viewModel.dataState.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown

    val backgroundColor = MaterialTheme.colorScheme.secondaryContainer.toArgb()
    val elevation = 1.dp
    val shadowColor = Color.Black.copy(alpha = 0.2f)
    val pxElevation = with(LocalDensity.current) { elevation.toPx() }

    val titles = listOf("Rules for usage", "Categories for usage")
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.drawBehind {
            if (expanded) {
                val cornerRadius = 12.dp.toPx()
                val paint = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = backgroundColor
                    setShadowLayer(pxElevation, 0f, pxElevation / 2, shadowColor.toArgb())
                }
                this.drawContext.canvas.nativeCanvas.apply {
                    save()
                    drawRoundRect(
                        0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint
                    )
                    restore()
                }
            }
        }) {
        CustomElevatedCard(
            modifier = Modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 2.dp,
                        horizontal = dimensionResource(R.dimen.padding_cards_content)
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_4))
                        ) {
//                            if (dataState.event.url != null) {
//                                Text(
//                                    dataState.event.url!!, style = TextStyle(
//                                        fontFamily = primaryFontFamily,
//                                        fontSize = 14.sp,
//                                        fontWeight = FontWeight.SemiBold,
//                                        color = tintColor
//                                    )
//                                )
//                            }
                            if (dataState.event.title != null) {
                                Text(
                                    dataState.event.title!!,
                                    style = TextStyle(
                                        fontFamily = primaryFontFamily,
                                        fontSize = 12.sp,
                                        color = tintColor
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Row {
                            IconAndTextRow(
                                modifier = Modifier.weight(2f),
                                text = dataState.event.score ?: "",
                                icon = painterResource(id = R.drawable.ic_flag),
                                tint = tintColor,
                                textStyle = TextStyle(
                                    color = tintColor
                                ),
                            )
                            IconAndTextRow(
                                modifier = Modifier.weight(3f),
                                text = dataState.event.type ?: "",
                                icon = painterResource(id = R.drawable.ic_info),
                                textStyle = TextStyle(
                                    color = tintColor
                                ),
                            )
                            IconAndTextRow(
                                modifier = Modifier.weight(4f),
                                text = if (dataState.event.eventDate != null) formatDateString(
                                    dataState.event.eventDate!!,
                                    outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                                ) else "N/A",
                                icon = painterResource(id = R.drawable.ic_clock),
                                textStyle = TextStyle(
                                    color = tintColor
                                ),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBorder(SideBorder.TOP, LocalColors.current.horizontalDivider)
                                .padding(vertical = 2.5.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    onEventClick(viewModel)
                                },
                                modifier = Modifier.height(30.dp),
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = tintColor
                                )
                            ) {
                                Icon(
                                    painterResource(R.drawable.dash_ic_search),
                                    contentDescription = null,
                                )
                            }
                            AppTextButton(
                                text = "Event Log",
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(30.dp),
                                textStyle = TextStyle(
                                    fontSize = 12.sp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = tintColor
                                )
                            ) {
                                onEventLogsClick(viewModel)
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            expanded = !expanded
                        }, modifier = Modifier.width(30.dp)
                    ) {
                        Icon(
                            icon, contentDescription = null, tint = tintColor
                        )
                    }
                }
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier,
            ) {
                SecondaryTabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = Color.Transparent,
                    contentColor = tintColor
                ) {
                    titles.forEachIndexed { index, title ->
                        Tab(
                            text = { Text(title) },
                            selected = tabIndex == index,
                            onClick = { tabIndex = index })
                    }
                }
                when (tabIndex) {
                    0 -> {
                        LaunchedEffect(Unit) {
                            viewModel.getRules()
                        }
                        when (dataState.eventRulesState) {
                            DataState.Loading -> LoadingRecordsView(Modifier.padding(12.dp))

                            DataState.Success -> if (dataState.eventRules.isEmpty()) {
                                EmptyRecordsView(Modifier.padding(12.dp))
                            } else {
                                dataState.eventRules.forEachIndexed { index, item ->

                                    EventRulesCard(
                                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
                                        info = item,
                                        colors = CardDefaults.elevatedCardColors(
                                            containerColor = Color.Transparent
                                        ),
                                        elevation = CardDefaults.cardElevation(
                                            defaultElevation = 0.dp
                                        ),
                                        addShadow = false
                                    )
                                    if (index < dataState.eventRules.lastIndex) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                                    }
                                }
                            }

                            else -> {}
                        }
                    }

                    1 -> {
                        LaunchedEffect(Unit) {
                            viewModel.getCategories()
                        }
                        when (dataState.eventCategoriesState) {
                            DataState.Loading -> LoadingRecordsView(Modifier.padding(12.dp))

                            DataState.Success -> if (dataState.eventCategories.isEmpty()) {
                                EmptyRecordsView(Modifier.padding(12.dp))

                            } else {
                                dataState.eventCategories.forEachIndexed { index, item ->
                                    EventCategoryCard(
                                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
                                        item = item
                                    )
                                    if (index < dataState.eventCategories.lastIndex) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                                    }
                                }
                            }

                            else -> {}
                        }
                    }
                }
            }
        }
    }
}*/

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        IncidentDetailsScreen(
            onBackClick = {}, onDeviceClick = {}, onUserClick = {},
            viewModel = TODO(),
            presetCommentsViewModel = TODO(),
            logsViewModel = TODO(),
            adjustScoreViewModel = TODO(),
            commonDataViewModel = TODO(),
            appCommonDataViewModel = TODO(),
            onNextIncidentClick = TODO()
        )
    }
}