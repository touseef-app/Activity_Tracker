package com.weatec.weatecportalv3.features.incidents.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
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
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.AppTextButton
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.LoadingRecordsView
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.FlagColor
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventCategoryCard
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventRulesCard
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventUsageInfoViewModel

@Composable
fun EventCard(
    viewModel: EventUsageInfoViewModel,
    tintColor: Color,
    flagTintColor: Color? = null,
    showEventLogs: Boolean,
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
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_4))
                    ) {
//                        Column(
//                            modifier = Modifier.padding(vertical = 10.dp),
//                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_4))
//                        ) {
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
//                        }

                        Row {
                            IconAndTextRow(
                                modifier = Modifier.weight(2f),
                                text = dataState.event.score ?: "",
                                icon = painterResource(id = R.drawable.ic_flag),
                                tint = flagTintColor
                                    ?: FlagColor.Companion.fromScore(dataState.event.score)?.color
                                    ?: tintColor,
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
                            if (showEventLogs) {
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
                            } else {
                                IconButton(
                                    onClick = {
                                        expanded = !expanded
                                    }, modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(
                                        icon, contentDescription = null, tint = tintColor
                                    )
                                }
                            }
                        }
                    }

                    if (showEventLogs) {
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
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    WeatecTheme {
//        EventCard()
//    }
//}