package com.weatec.weatecportalv3.features.incidents.presentation.unreviewed_flags


import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.FlagColor
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerController
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.di.IncidentUsageInfoViewModelFactoryEntryPoint
import com.weatec.weatecportalv3.features.incidents.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.features.incidents.presentation.adjust_score_dialog.AdjustScoreDialog
import com.weatec.weatecportalv3.features.incidents.presentation.adjust_score_dialog.AdjustScoreViewModel
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventUsageInfoDialog
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventUsageInfoViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.features.incidents.presentation.components.EventCard
import com.weatec.weatecportalv3.features.incidents.presentation.components.getDeviceIcon
import dagger.hilt.android.EntryPointAccessors

@Composable
fun UnreviewedFlagsScreen(
    viewModel: UnreviewedFlagsViewModel = hiltViewModel(),
    adjustScoreViewModel: AdjustScoreViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val showAdjustRuleDialog = remember { mutableStateOf(false) }
    val showAdjustScoreDialog = remember { mutableStateOf(false) }
//    val showUsageInfoDialog = remember { mutableStateOf(false) }
//    val titles = listOf("Rules for Usage", "Category for Usage")
//    val tabIndex = remember { mutableIntStateOf(0) }

    val showEventUsageInfoDialog = remember { mutableStateOf<EventUsageInfoViewModel?>(null) }
    val tintColor = LocalColors.current.textFieldHint
    val factory = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext, IncidentUsageInfoViewModelFactoryEntryPoint::class.java
        ).incidentUsageInfoViewModelFactory()
    }

    val viewState by viewModel.unreviewedIncidentState.collectAsState()


    LaunchedEffect(Unit) {

        snapshotFlow { viewState.statusWiseIncidentState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.updateIncidentState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.Success -> {
//                        viewModel.showLoader.value = false
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.unreviewedIncidentState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { viewState.skipIncidentState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.SuccessWithMessage -> {
//                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { viewState.clearIncidentState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.SuccessWithMessage -> {
//                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(
                    id = R.string.unreviewed_flag
                ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                    drawerController.open()
                }, rightView = {
                    if (viewState.statusWiseIncidentCount != null) {
                        Badge(
                            modifier = Modifier,
                            containerColor = Color.Red, contentColor = Color.White
                        ) {
                            Text(
                                "${viewState.statusWiseIncidentCount?.openCount ?: ""}",
                                style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontWeight = FontWeight.Normal,
                                )
                            )
                        }
                    }
                })
        },
        content = { paddingValues ->

            Box(modifier = Modifier.fillMaxSize()) {
                if ((viewState.statusWiseIncidentCount == null || viewState.statusWiseIncidentCount?.openCount == 0) && viewState.statusWiseIncidentState != DataState.Loading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "All Un-Reviewed Flags are processed!",
                                modifier = Modifier.fillMaxWidth(),
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                }

                AnimatedVisibility(
                    visible = (!viewModel.showLoader.value && ((viewState.statusWiseIncidentCount?.openCount ?: 0) > 0 )  && viewState.unreviewedIncident == null ),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    NoContentView(
                        "Failed to fetch incident.",
                        icon = painterResource(R.drawable.tab_incident),
                        actionTitle = "Retry",
                        onRetry = {
                            viewModel.refreshAll()
                        })
                }

                if (viewState.unreviewedIncident != null) {
                    val viewModelMap =
                        remember { mutableStateMapOf<String, EventUsageInfoViewModel>() }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxWidth()
                            .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                    ) {
                        item {}

                        item {
                            IncidentInfoCard(
                                incident = viewState.unreviewedIncident,
                                commonDataViewModel,
                                onClick = {})
                        }

                        item {
                            CustomElevatedCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(dimensionResource(R.dimen.padding_cards_content)),
                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                                ) {
                                    Row {
                                        IconTonalButton(
                                            text = stringResource(R.string.send_to_local_wmrc),
                                            modifier = Modifier
                                                .height(dimensionResource(id = R.dimen.button_large_height))
                                                .weight(1f),
                                            textModifier = Modifier.padding(start = 5.dp),
                                            icon = {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.Send,
                                                    modifier = Modifier.size(24.dp),
                                                    contentDescription = "drawable_icons",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            onClick = {
                                                PermissionsManager.canViewModule(Module.Dashboard.Statistics)
                                                viewModel.updateIncident("WaitingForWMRC")
                                            }
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        IconTonalButton(
                                            text = stringResource(R.string.request_rule_adj),
                                            modifier = Modifier
                                                .height(dimensionResource(id = R.dimen.button_large_height))
                                                .weight(1f),
                                            textModifier = Modifier.padding(start = 5.dp),
                                            icon = {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_switch),
                                                    modifier = Modifier.size(24.dp),
                                                    contentDescription = "drawable_icons",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            onClick = {
                                                showAdjustRuleDialog.value = true
                                            }
                                        )

                                    }
                                    Row {
                                        IconTonalButton(
                                            text = stringResource(R.string.adj_score_comment),
                                            modifier = Modifier
                                                .height(dimensionResource(id = R.dimen.button_large_height))
                                                .weight(1f),
                                            textModifier = Modifier.padding(start = 5.dp),
                                            icon = {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_speedometer),
                                                    modifier = Modifier.size(24.dp),
                                                    contentDescription = "drawable_icons",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            onClick = {
                                                showAdjustScoreDialog.value = true
                                            }
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        IconTonalButton(
                                            text = stringResource(R.string.clear_incident),
                                            modifier = Modifier
                                                .height(dimensionResource(id = R.dimen.button_large_height))
                                                .weight(1f),
                                            textModifier = Modifier.padding(start = 5.dp),
                                            icon = {
                                                Image(
                                                    painter = painterResource(id = R.drawable.ic_green_dot),
                                                    modifier = Modifier.size(24.dp),
                                                    contentDescription = "drawable_icons",
                                                )
                                            },
                                            onClick = {
                                                viewModel.clearIncident(
                                                    viewState.unreviewedIncident?.incidentId ?: -1,
                                                    deviceId = viewState.unreviewedIncident?.deviceCD ?: ""
                                                )
                                            }
                                        )

                                    }

                                    FormTextField(
                                        value = viewModel.comment.value,
                                        onValueChange = { viewModel.comment.value = it },
                                        label = stringResource(R.string.comments),
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                stringResource(id = R.string.usage_on_incident), style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                        if (viewState.usageOnIncidentList.isEmpty() && viewState.usageState == DataState.Success) {
                            item {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    NoContentView(
                                        "No data found",
                                        modifier = Modifier.fillMaxWidth(),
                                        icon = painterResource(R.drawable.tab_incident),
                                    )
                                }
                            }
                        }
                        items(viewState.usageOnIncidentList) { item ->
                            val vm = viewModelMap.getOrPut(item.eventId.toString()) {
                                val store = ViewModelStore()
                                val provider =
                                    ViewModelProvider(store, object : ViewModelProvider.Factory {
                                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                            @Suppress("UNCHECKED_CAST") return factory.create(item) as T
                                        }
                                    })
                                provider[EventUsageInfoViewModel::class.java]
                            }

                            EventCard(
                                vm,
                                tintColor = tintColor,
                                flagTintColor = FlagColor.Companion.fromString(viewState.unreviewedIncident?.refLevelDisplayCd)?.color
                                    ?: Color.Red,
                                showEventLogs = false,
                                onEventLogsClick = { showEventUsageInfoDialog.value = it },
                                onEventClick = { showEventUsageInfoDialog.value = it })

//                            UsageOnIncidentCard(
//                                titles = titles,
//                                item.eventId == viewModel.selectedEventIdToExpandCard.value,
//                                tabIndex = tabIndex,
//                                rulesState = viewState.usageRulesState,
//                                rulesList = viewState.usageRulesList,
//                                categoryState = viewState.usageCategoriesState,
//                                categoriesList = viewState.usageCategoriesList,
//                                event = item,
//                                onSearchClick = {
//                                    viewModel.selectedEventForDialogue.value = item
//                                    showUsageInfoDialog.value = true
//
//                                    // call api only if we already have no data for the selected eventId
//                                    if (item.eventRulesEventId != viewState.usageRulesList.firstOrNull()?.eventId) {
//                                        viewModel.getUsageRules(item.eventRulesEventId ?: -1)
//                                        viewModel.getUsageCategories(
//                                            item.eventCategoryEventId ?: -1
//                                        )
//                                    }
//                                },
//                                onExpandClick = { isExpanding ->
//                                    if (isExpanding) {
//                                        viewModel.selectedEventIdToExpandCard.value = item.eventId
//                                    } else {
//                                        viewModel.selectedEventIdToExpandCard.value = null
//                                    }
//
//                                    // call api only if we already have no data for the selected eventId
//                                    if (item.eventRulesEventId != viewState.usageRulesList.firstOrNull()?.eventId) {
//                                        viewModel.getUsageRules(item.eventRulesEventId ?: -1)
//                                        viewModel.getUsageCategories(
//                                            item.eventCategoryEventId ?: -1
//                                        )
//                                    }
//                                },
//                                onClick = {}
//                            )
                        }

                        item {
                            Column {
                                Text(
                                    stringResource(R.string.skipping_incident),
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface)/*.merge(textStyle)*/,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                TonalButton(
                                    text = "Next incident",
                                    contentPadding = PaddingValues(4.dp),
                                    iconAlignment = Alignment.CenterEnd,
                                    onClick = {
                                        viewModel.skipIncident(
                                            viewState.unreviewedIncident?.incidentId ?: -1
                                        )
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    border = BorderStroke(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                    ),
                                )

                            }
                        }

                        item {
                            Spacer(modifier = Modifier.padding(5.dp))
                        }
                    }
                }

                if (viewModel.showLoader.value) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {}
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                }
            }
        }
    )

    AnimatedVisibility(
        visible = showEventUsageInfoDialog.value != null, enter = fadeIn(), exit = fadeOut()
    ) {
        val vm = showEventUsageInfoDialog.value
        if (vm != null) {
            EventUsageInfoDialog(
                vm
            ) {
                showEventUsageInfoDialog.value = null
            }
        }
    }

    AnimatedVisibility(
        visible = showAdjustRuleDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AdjustScoreDialog(
            viewModel = adjustScoreViewModel,
            dialogLabel = stringResource(R.string.request_rule_adjustment),
            adjustingRuleForUnreviewedFlag = true,
            incident = viewState.unreviewedIncident ?: Incident(),
            onBackClick = {
                showAdjustRuleDialog.value = false
            },
            onUpdate = {
                showAdjustRuleDialog.value = false
                viewModel.refreshAll()
            })
    }

    AnimatedVisibility(
        visible = showAdjustScoreDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AdjustScoreDialog(
            viewModel = adjustScoreViewModel,
            dialogLabel = stringResource(R.string.adj_score_comments),
            adjustingRuleAndScoreForUnreviewedFlag = true,
            incident = viewState.unreviewedIncident ?: Incident(),
            onBackClick = {
                showAdjustScoreDialog.value = false
            },
            onUpdate = {
                showAdjustScoreDialog.value = false
                viewModel.refreshAll()
            })
    }

//    AnimatedVisibility(
//        visible = showUsageInfoDialog.value, enter = fadeIn(), exit = fadeOut()
//    ) {
//        UsageInfoDialog(
//            dialogLabel = stringResource(R.string.usage_info),
//            titles = titles,
//            tabIndex = tabIndex,
//            rulesState = viewState.usageRulesState,
//            rulesList = viewState.usageRulesList,
//            categoryState = viewState.usageCategoriesState,
//            categoriesList = viewState.usageCategoriesList,
//            event = viewModel.selectedEventForDialogue.value,
//            onBackClick = {
//                showUsageInfoDialog.value = false
//            }
//        )
//    }

}

@Composable
fun IconTonalButton(
    text: String,
    modifier: Modifier,
    textModifier: Modifier,
    icon: @Composable() (() -> Unit),
    onClick: () -> Unit
) {
    TonalButton(
        text = text,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.W700,
            textAlign = TextAlign.Center
        ),
        contentPadding = PaddingValues(4.dp),
        icon = icon,
        iconAlignment = Alignment.CenterEnd,
        onClick = { onClick() },
        modifier = modifier,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ),
        border = BorderStroke(
            width = 2.dp,
            color = MaterialTheme.colorScheme.primary,
        ),
        contentAlignment = Alignment.CenterStart,
        textModifier = textModifier,
    )
}

@Composable
private fun IncidentInfoCard(
    incident: Incident? = null,
    commonDataViewModel: CommonDataViewModel,
    onClick: () -> Unit
) {
    CustomElevatedCard(
        onClick = onClick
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
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "${incident?.incidentId ?: ""}",
                    icon = painterResource(R.drawable.comment_id),
                    border = SideBorder.BOTTOM
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = incident?.score ?: "",
                    icon = painterResource(R.drawable.ic_flag),
                    tint = FlagColor.Companion.fromString(incident?.refLevelDisplayCd)?.color
                        ?: Color.Red,
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                    border = SideBorder.BOTTOM
                )
            }

            Text(
                incident?.name ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            Text(
                incident?.description ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBorder(SideBorder.TOP, LocalColors.current.horizontalDivider),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident?.createdAt ?: "",
                    icon = painterResource(R.drawable.ic_clock),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    commonDataViewModel.devicesList.value.firstOrNull { it.typeId == incident?.deviceCategoryTypeNr }?.name
                        ?: "",
                    painterResource(R.drawable.ic_device_type),
                )
            }
        }
    }
}


//@Composable
//fun UsageOnIncidentCard(
//    titles: List<String>,
//    isExpanded: Boolean,
//
//    tabIndex: MutableIntState,
//    rulesState: DataState,
//    rulesList: List<Rule>,
//    categoryState: DataState,
//    categoriesList: List<EventCategory>,
//    event: Event,
//    onClick: () -> Unit,
//    onSearchClick: () -> Unit,
//    onExpandClick: (Boolean) -> Unit,
//) {
//    val showMore = remember { mutableStateOf(false) }
//    val maxLine = if (showMore.value) Int.MAX_VALUE else 2
//    val backgroundColor = MaterialTheme.colorScheme.secondaryContainer.toArgb()
//    val elevation = 1.dp
//    val shadowColor = Color.Black.copy(alpha = 0.2f)
//    val pxElevation = with(LocalDensity.current) { elevation.toPx() }
//
//    Column(
//        Modifier.drawBehind {
//            if (isExpanded) {
//                val cornerRadius = 12.dp.toPx()
//                val paint = Paint().asFrameworkPaint().apply {
//                    isAntiAlias = true
//                    color = backgroundColor
//                    setShadowLayer(pxElevation, 0f, pxElevation / 2, shadowColor.toArgb())
//                }
//                this.drawContext.canvas.nativeCanvas.apply {
//                    save()
//                    drawRoundRect(
//                        0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint
//                    )
//                    restore()
//                }
//            }
//        }
//    ) {
//        CustomElevatedCard(
//            onClick = onClick
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(
//                        vertical = 2.dp,
//                        horizontal = dimensionResource(R.dimen.padding_cards_content)
//                    )
//            ) {
//                Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
//
//                Row(
//                    Modifier.fillMaxWidth(),
//                    verticalAlignment = Alignment.CenterVertically
//                )
//                {
//                    Text(
//                        event.title ?: "",
//                        style = TextStyle(
//                            fontFamily = primaryFontFamily,
//                            fontWeight = FontWeight.SemiBold,
//                            fontSize = 14.sp,
//                            color = MaterialTheme.colorScheme.onBackground
//                        ),
//                        modifier = Modifier.weight(1f),
//                        maxLines = maxLine,
//                        overflow = TextOverflow.Ellipsis
//                    )
//
//                    IconButton(
//                        onClick = {
//                            showMore.value = !showMore.value
//                        }) {
//                        Icon(
//                            imageVector = if (showMore.value) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
//                            contentDescription = null,
//                            tint = MaterialTheme.colorScheme.primary
//                        )
//                    }
//
//                }
//                Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
//
//                HorizontalDivider(
//                    modifier = Modifier.padding(horizontal = 2.dp),
//                    color = LocalColors.current.horizontalDivider,
//                    thickness = 1.0.dp
//                )
//
//                Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
//
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
//                ) {
//                    HeadingWithText(
//                        modifier = Modifier.weight(1f),
//                        headingText = "Type",
//                        text = event.type ?: "",
//                    )
//                    HeadingWithText(
//                        modifier = Modifier.weight(1f),
//                        headingText = "Score",
//                        text = event.score ?: "",
//                    )
//                }
//                Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))
//
//                HeadingWithText(
//                    modifier = Modifier.fillMaxWidth(),
//                    headingText = "URL",
//                    text = event.url ?: "N/A",
//                )
//                Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))
//
//                HorizontalDivider(
//                    modifier = Modifier.padding(horizontal = 2.dp),
//                    color = LocalColors.current.horizontalDivider,
//                    thickness = 1.0.dp
//                )
//
//                IconAndTextRow(
//                    modifier = Modifier.fillMaxWidth(),
//                    text = if (event.createdAt != null) formatDateString(
//                        event.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
//                    ) else "N/A",
//                    icon = painterResource(R.drawable.ic_clock),
//                    rightView = {
//                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
//                            IconButton(
//                                onClick = { onSearchClick() }) {
//                                Icon(
//                                    imageVector = Icons.Default.Search,
//                                    contentDescription = null,
//                                    tint = MaterialTheme.colorScheme.primary
//                                )
//                            }
//                            IconButton(
//                                onClick = { onExpandClick(!isExpanded) }) {
//                                Icon(
//                                    imageVector = if (isExpanded) Icons.Default.Add else Icons.Default.Add,
//                                    contentDescription = null,
//                                    tint = MaterialTheme.colorScheme.primary
//                                )
//                            }
//                        }
//                    }
//                )
//
//            }
//        }
//
//        AnimatedVisibility(visible = isExpanded) {
//            Column {
//                HorizontalDivider(
//                    modifier = Modifier.padding(horizontal = 2.dp),
//                    color = LocalColors.current.horizontalDivider,
//                    thickness = 1.0.dp
//                )
//
//                SecondaryTabRow(
//                    selectedTabIndex = tabIndex.intValue,
//                    containerColor = Color.Transparent,
//                    contentColor = MaterialTheme.colorScheme.surfaceVariant
//                ) {
//                    titles.forEachIndexed { index, title ->
//                        Tab(
//                            text = { Text(title) },
//                            selected = tabIndex.intValue == index,
//                            onClick = { tabIndex.intValue = index })
//                    }
//                }
//
//                Column(
//                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
//                ) {
//                    when (tabIndex.intValue) {
//                        0 -> {
//                            when (rulesState) {
//                                DataState.Loading -> {
//                                    LoadingRecordsView()
//                                }
//
//                                is DataState.Idle -> {}
//
//                                DataState.Success -> {
//                                    if (rulesList.isEmpty()) {
//                                        EmptyRecordsView()
//                                    } else {
//                                        rulesList.forEach { item ->
//                                            EventRulesCard(
//                                                info = item,
//                                                colors = CardDefaults.elevatedCardColors(
//                                                    containerColor = Color.Transparent
//                                                ),
//                                                elevation = CardDefaults.cardElevation(
//                                                    defaultElevation = 0.dp
//                                                ),
//                                                addShadow = false
//                                            )
//                                        }
//                                    }
//                                }
//
//                                else -> {}
//
//                            }
//                        }
//
//                        1 -> {
//                            when (categoryState) {
//                                DataState.Loading -> {
//                                    LoadingRecordsView()
//                                }
//
//                                is DataState.Idle -> {}
//
//                                DataState.Success -> {
//                                    if (categoriesList.isEmpty()) {
//                                        EmptyRecordsView()
//                                    } else {
//                                        categoriesList.forEach { item ->
//                                            EventCategoryCard(
//                                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
//                                                item = item
//                                            )
////                                            CategoryInfoCard(
////                                                info = item,
////                                                colors = CardDefaults.elevatedCardColors(
////                                                    containerColor = Color.Transparent
////                                                ),
////                                                elevation = CardDefaults.cardElevation(
////                                                    defaultElevation = 0.dp
////                                                ),
////                                                addShadow = false
////                                            )
//                                        }
//                                    }
//                                }
//
//                                else -> {}
//
//                            }
//                        }
//
//                    }
//                }
//            }
//        }
//    }
//    /*CustomElevatedCard(
//        onClick = onClick
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(
//                    vertical = 2.dp,
//                    horizontal = dimensionResource(R.dimen.padding_cards_content)
//                )
//                .drawBehind {
//                if (isExpanded) {
//                    val cornerRadius = 12.dp.toPx()
//                    val paint = Paint().asFrameworkPaint().apply {
//                        isAntiAlias = true
//                        color = backgroundColor
//                        setShadowLayer(pxElevation, 0f, pxElevation / 2, shadowColor.toArgb())
//                    }
//                    this.drawContext.canvas.nativeCanvas.apply {
//                        save()
//                        drawRoundRect(
//                            0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint
//                        )
//                        restore()
//                    }
//                }
//            }
//        ) {
//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
//
//            Row(
//                Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically)
//            {
//                Text(
//                    event.title ?: "",
//                    style = TextStyle(
//                        fontFamily = primaryFontFamily,
//                        fontWeight = FontWeight.SemiBold,
//                        fontSize = 14.sp,
//                        color = MaterialTheme.colorScheme.onBackground
//                    ),
//                    modifier = Modifier.weight(1f),
//                    maxLines = maxLine,
//                    overflow = TextOverflow.Ellipsis
//                )
//
//                IconButton(
//                    onClick = {
//                    showMore.value = !showMore.value
//                }) {
//                    Icon(
//                        imageVector = if(showMore.value)Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.primary
//                    )
//                }
//
//            }
//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
//
//            HorizontalDivider(
//                modifier = Modifier.padding(horizontal = 2.dp),
//                color = LocalColors.current.horizontalDivider,
//                thickness = 1.0.dp
//            )
//
//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
//
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
//            ) {
//                HeadingWithText(
//                    modifier = Modifier.weight(1f),
//                    headingText = "Type",
//                    text = event.type ?: "",
//                )
//                HeadingWithText(
//                    modifier = Modifier.weight(1f),
//                    headingText = "Score",
//                    text = event.score ?: "",
//                )
//            }
//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))
//
//            HeadingWithText(
//                modifier = Modifier.fillMaxWidth(),
//                headingText = "URL",
//                text = event.url ?: "N/A",
//            )
//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))
//
//            HorizontalDivider(
//                modifier = Modifier.padding(horizontal = 2.dp),
//                color = LocalColors.current.horizontalDivider,
//                thickness = 1.0.dp
//            )
//
//            IconAndTextRow(
//                modifier = Modifier.fillMaxWidth(),
//                text = if (event.createdAt != null) formatDateString(
//                    event.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
//                ) else "N/A",
//                icon = painterResource(R.drawable.ic_clock),
//                rightView = {
//                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
//                        IconButton(
//                            onClick = { onSearchClick() }) {
//                            Icon(
//                                imageVector = Icons.Default.Search,
//                                contentDescription = null,
//                                tint = MaterialTheme.colorScheme.primary
//                            )
//                        }
//                        IconButton(
//                            onClick = { onExpandClick(!isExpanded) }) {
//                            Icon(
//                                imageVector = if(isExpanded) Icons.Default.Add else Icons.Default.Add,
//                                contentDescription = null,
//                                tint = MaterialTheme.colorScheme.primary
//                            )
//                        }
//                    }
//                }
//            )
//
//
//            AnimatedVisibility(visible = isExpanded) {
//                Column {
//                    HorizontalDivider(
//                        modifier = Modifier.padding(horizontal = 2.dp),
//                        color = LocalColors.current.horizontalDivider,
//                        thickness = 1.0.dp
//                    )
//
//                    SecondaryTabRow(
//                        selectedTabIndex = tabIndex.intValue,
//                        containerColor = Color.Transparent,
//                        contentColor = MaterialTheme.colorScheme.surfaceVariant
//                    ) {
//                        titles.forEachIndexed { index, title ->
//                            Tab(
//                                text = { Text(title) },
//                                selected = tabIndex.intValue == index,
//                                onClick = { tabIndex.intValue = index })
//                        }
//                    }
//
//                    Column(
//                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
//                    ) {
//                        when (tabIndex.intValue) {
//                            0 -> {
//                                when (rulesState) {
//                                    DataState.Loading -> {
//                                        LoadingRecordsView()
//                                    }
//
//                                    is DataState.Idle -> {}
//
//                                    DataState.Success -> {
//                                        if (rulesList.isEmpty()) {
//                                            EmptyRecordsView()
//                                        } else {
//                                            rulesList.forEach { item ->
//                                                EventRulesCard(info = item)
//                                            }
//                                        }
//                                    }
//
//                                    else -> {}
//
//                                }
//                            }
//
//                            1 -> {
//                                when (categoryState) {
//                                    DataState.Loading -> {
//                                        LoadingRecordsView()
//                                    }
//
//                                    is DataState.Idle -> {}
//
//                                    DataState.Success -> {
//                                        if (categoriesList.isEmpty()) {
//                                            EmptyRecordsView()
//                                        } else {
//                                            categoriesList.forEach { item ->
//                                                CategoryInfoCard(
//                                                    info = item,
//                                                )
//                                            }
//                                        }
//                                    }
//
//                                    else -> {}
//
//                                }
//                            }
//
//                        }
//                    }
//                }
//            }
////            if(isExpanded){
////                HorizontalDivider(
////                    modifier = Modifier.padding(horizontal = 2.dp),
////                    color = LocalColors.current.horizontalDivider,
////                    thickness = 1.0.dp
////                )
////
////                SecondaryTabRow(
////                    selectedTabIndex = tabIndex.intValue,
////                    containerColor = Color.Transparent,
////                    contentColor = MaterialTheme.colorScheme.surfaceVariant
////                ) {
////                    titles.forEachIndexed { index, title ->
////                        Tab(
////                            text = { Text(title) },
////                            selected = tabIndex.intValue == index,
////                            onClick = { tabIndex.intValue = index })
////                    }
////                }
////
////                Column(
////                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
////                ) {
////                    when (tabIndex.intValue) {
////                        0 -> {
////                            when (rulesState) {
////                                DataState.Loading -> {
////                                    LoadingRecordsView()
////                                }
////
////                                is DataState.Idle -> {}
////
////                                DataState.Success -> {
////                                    if (rulesList.isEmpty()) {
////                                        EmptyRecordsView()
////                                    } else {
////                                        rulesList.forEach { item ->
////                                            EventRulesCard(info = item)
////                                        }
////                                    }
////                                }
////
////                                else -> {}
////
////                            }
////                        }
////
////                        1 -> {
////                            when (categoryState) {
////                                DataState.Loading -> {
////                                    LoadingRecordsView()
////                                }
////
////                                is DataState.Idle -> {}
////
////                                DataState.Success -> {
////                                    if (categoriesList.isEmpty()) {
////                                        EmptyRecordsView()
////                                    } else {
////                                        categoriesList.forEach { item ->
////                                            CategoryInfoCard(
////                                                info = item,
////                                            )
////                                        }
////                                    }
////                                }
////
////                                else -> {}
////
////                            }
////                        }
////
////                    }
////                }
////            }
//
//        }
//    }*/
//}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }
    WeatecTheme {
        CompositionLocalProvider(LocalDrawerController provides drawerController) {
            UnreviewedFlagsScreen()
        }
    }
}