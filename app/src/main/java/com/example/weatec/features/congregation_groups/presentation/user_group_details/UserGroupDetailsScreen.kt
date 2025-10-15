package com.example.weatec.features.congregation_groups.presentation.user_group_details

import android.R.attr.shadowColor
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.slideIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.EmptyRecordsView
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.DevicesInfo
import com.example.weatec.features.congregation_groups.data.GroupUser
import com.example.weatec.features.system_rules.data.Rule
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UserGroupDetailsScreen(
    viewModel: UserGroupDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onUpdate: () -> Unit,
    onDelete: (CongregationGroup?) -> Unit
) {

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showDeleteDialog = remember { mutableStateOf(false) }
    val titles = listOf(
        stringResource(R.string.group_details),
        stringResource(R.string.users_and_devices),
        stringResource(R.string.group_rules)
    )
    var tabIndex by remember { mutableIntStateOf(0) }

    val detailsState by viewModel.detailsState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onDelete(viewModel.userGroup.value)
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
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
            stringResource(R.string.group_info),
            onLeftClick = {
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
                    if (PermissionsManager.canViewModule(Module.Groups.Delete)) {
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
            })

        Column(
//            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            if (viewModel.userGroup.value != null) {
                TabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.surfaceVariant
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
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimensionResource(R.dimen.padding_screens))
                                .padding(top = dimensionResource(R.dimen.padding_between_content)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                        ) {

                            FormTextField(
                                modifier = Modifier,
                                value = viewModel.name.value ?: "",
                                onValueChange = {
                                    viewModel.name.value = it
                                },
                                label = stringResource(R.string.group_name) + "*",
                                validator = NotEmptyValidator("Title"),
                                isFormSubmit = viewModel.validateForm.value,
                            )

                            if(PermissionsManager.canViewModule(Module.Groups.Update)){
                                AppFilledButton(
                                    text = stringResource(id = R.string.save),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    viewModel.validateForm.value = true
                                    viewModel.onSave()
                                    focusManager.clearFocus()
                                }
                            }
                        }
                    }

                    1 -> {
                        if (detailsState.usersState == DataState.Idle) {
                            LaunchedEffect(Unit) {
                                viewModel.getUsers()
                            }
                        } else if (detailsState.usersState == DataState.Loading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        } else if (detailsState.users.isEmpty()) {
                            NoContentView("No Users Found", null)
                        } else {
                            LazyColumn(
                                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                            ) {
                                item {}

                                items(detailsState.users) { item ->
                                    UserCard(
                                        groupUser = item,
                                    )
                                }

                                item {}
                            }
                        }
                    }

                    2 -> {
                        if (detailsState.rulesState == DataState.Idle) {
                            LaunchedEffect(Unit) {
                                viewModel.getRules()
                            }
                        } else if (detailsState.rulesState == DataState.Loading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        } else if (detailsState.rules.isEmpty()) {
                            NoContentView("No Rules Found", null)
                        } else {
                            LazyColumn(
                                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                            ) {
                                item {}

                                items(detailsState.rules) { item ->
                                    RuleCard(
                                        info = item,
                                    )
                                }

                                item {}
                            }
                        }
                    }


                    else -> EmptyRecordsView()

                }

            }
        }

        if (viewModel.showLoader.value) {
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
                    viewModel.deleteGroup()
                },
                onCancel = {
                    showDeleteDialog.value = false
                })
        }
    }
}

@Composable
fun RuleCard(info: Rule) {
    CustomElevatedCard() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                info.refRuleTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.rule_type),
                        text = it,
                    )
                }
                info.adjustTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.points_type),
                        text = it,
                    )
                }
                info.valueTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.url_keyword),
                        text = it,
                    )
                }
                info.pointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.points),
                        text = it,
                    )
                }
                info.user?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.user_name),
                        text = it,
                    )
                }
                info.device?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.device_name),
                        text = it,
                    )
                }
                info.finalYn?.let {
                    HeadingWithText(
                        modifier = Modifier,
                        headingText = stringResource(R.string.final_),
                        text = it,
                    )
                }
            }
        }
    }
}

@Composable
private fun UserCard(groupUser: GroupUser) {

    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown

    val backgroundColor = MaterialTheme.colorScheme.secondaryContainer.toArgb()
    val elevation = 1.dp
    val shadowColor = Color.Black.copy(alpha = 0.2f)
    val pxElevation = with(LocalDensity.current) { elevation.toPx() }

    val titles = listOf("Devices for User")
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
            modifier = Modifier,
            onClick = {
                expanded = !expanded
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        groupUser.username?.let {
                            HeadingWithText(
                                modifier = Modifier.weight(1f),
                                headingText = stringResource(R.string.user_name),
                                text = it,
                            )
                        }
                        groupUser.fullName?.let {
                            HeadingWithText(
                                modifier = Modifier.weight(1f),
                                headingText = stringResource(R.string.full_name),
                                text = it,
                            )
                        }
                        groupUser.role?.name?.let {
                            HeadingWithText(
                                modifier = Modifier.weight(1f),
                                headingText = stringResource(R.string.user_type),
                                text = it,
                            )
                        }
                        groupUser.companyName?.takeIf { it.isNotEmpty() }?.let { it ->
                            HeadingWithText(
                                modifier = Modifier.weight(1f),
                                headingText = stringResource(R.string.company_name),
                                text = it,
                            )
                        }
                    }
                }
                IconButton(
                    onClick = {
                        expanded = !expanded
                    }, modifier = Modifier.width(30.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = LocalColors.current.textFieldHint
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = expanded,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                TabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = Color.Transparent,
                    contentColor = LocalColors.current.textFieldHint
                ) {
                    titles.forEachIndexed { index, title ->
                        Tab(
                            text = { Text(title) },
                            selected = tabIndex == index,
                            onClick = { tabIndex = index })
                    }
                }
                if (groupUser.devices?.isNotEmpty() == true) {
                    groupUser.devices.forEachIndexed { index, item ->
                        DeviceCard(item)
                        if (index < groupUser.devices.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                        }
                    }
                } else {
                    NoContentView("No Devices Found", null)
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(device: DevicesInfo) {
    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        addShadow = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                device.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.name),
                        text = it,
                    )
                }
                device.deviceTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.device_id),
                        text = it,
                    )
                }
                device.platform?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.platform),
                        text = it,
                    )
                }
                device.subscription?.subscriptionTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.subscription),
                        text = it,
                    )
                }
                device.onlineYN?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.online),
                        text = it,
                    )
                }
                device.deviceType?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.type),
                        text = it,
                    )
                }
            }
        }
    }
}