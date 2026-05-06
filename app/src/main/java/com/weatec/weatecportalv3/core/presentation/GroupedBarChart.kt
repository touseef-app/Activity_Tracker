package com.weatec.weatecportalv3.core.presentation

import android.R.attr.value
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.utils.formatGraphLabels
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlin.collections.first
import kotlin.collections.firstOrNull
import kotlin.collections.flatMap
import kotlin.collections.map
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.min
import kotlin.math.pow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupedBarChart(
    chartData: List<BarChartData>,
) {

    val legends = chartData.map {
        ChartLegend(
            it.title,
            it.color
        )
    }

    val maxYValue = chartData
        .flatMap { it.data }      // combine all PointData lists into one list
        .maxOfOrNull { it.yValue } // find the maximum yValue (returns null if list is empty)
        ?: 0f

    Column {
        ScrollableGroupBarChart(
            chartData = chartData,
            maxValue = roundUpToNiceNumber(maxYValue),/*600000f*/
        )

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 50.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            maxItemsInEachRow = 2
        ) {
            legends.forEach {
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    ChartLegendLabel(it.title, it.color)
                }
            }
        }
    }
}

private fun roundUpToNiceNumber(value: Float): Float {
    if (value == 0f) return 0f
    val magnitude = 10.0.pow(floor(log10(value.toDouble()))).toFloat()
    val normalized = value / magnitude

    // Instead of fixed 1,2,5,10 — use roundedUp to next 0.5 or 1 multiple
    val roundedNormalized = ceil(normalized * 2) / 2  // rounds to next 0.5 step (e.g. 5.2 → 5.5)
    val rounded = roundedNormalized * magnitude

    // Make sure we round to a “nice” multiple like 1, 2, 3, 5, 6, 8, or 10
    val candidates = listOf(1f, 2f, 3f, 4f, 5f, 6f, 8f, 10f)
    val nearest = candidates.firstOrNull { it * magnitude >= value } ?: 10f
    return nearest * magnitude
}

@Composable
private fun ChartLegendLabel(text: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color)
        ) {}
        Text(
            text, style = TextStyle(
                fontSize = 12.sp, fontFamily = primaryFontFamily, color = color
            )
        )
    }
}

@Composable
private fun ScrollableGroupBarChart(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(300.dp),
    chartData: List<BarChartData>,
    maxValue: Float,
    ySteps: Int = 4,
    groupSpacingFraction: Float = 0.25f,
    groupSlotWidth: Dp = 80.dp, // width reserved per group
) {

    val groups: List<String> = chartData.first().data.map { it.xLabel }
    val totalBars = chartData.size
    val seriesSize = chartData.first().data.size

    data class PointInfo(val seriesName: String, val xLabel: String, val value: Float)

    val data: MutableList<List<PointInfo>> = mutableListOf()
    for (i in 0 until seriesSize) {
        val list: MutableList<PointInfo> = mutableListOf()
        for (j in 0 until totalBars) {
            list.add(
                PointInfo(
                    seriesName = chartData[j].infoTitle,
                    xLabel = chartData[j].data[i].xLabel,
                    value = chartData[j].data[i].yValue
                )
            )
        }
        data.add(list)
    }
    val seriesColors: List<Color> = chartData.map { it.color }

    val leftAxisWidth = 48.dp
    val bottomAxisHeight = 32.dp
    val topPadding = 8.dp
    val rightPadding = 8.dp
    val scrollState = rememberScrollState()
    val totalWidth = groupSlotWidth * groups.size
    val lineColor = MaterialTheme.colorScheme.onSurface

    var selectedBar by remember { mutableStateOf<List<BarInfo>?>(null) }
    val bars = remember { mutableStateListOf<List<BarInfo>>() }
//    val bars = remember { mutableStateListOf<BarInfo>() }
    val isDarkTheme = isSystemInDarkTheme()

    LaunchedEffect(scrollState.value) {
        selectedBar = null
    }

    Box(modifier) {
        Row(
            modifier = Modifier
                .padding(start = leftAxisWidth, end = rightPadding)
                .horizontalScroll(scrollState)
        ) {
            Canvas(
                modifier = Modifier
                    .width(totalWidth)
                    .height(300.dp - bottomAxisHeight - topPadding)
                    .padding(top = topPadding /*bottom = bottomAxisHeight*/)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            if (selectedBar != null) {
                                val barsGroup = selectedBar!!
                                val groupLeft = barsGroup.minOf { it.left }
                                val groupTop = barsGroup.minOf { it.top }
                                val groupRight = barsGroup.maxOf { it.right }
                                val groupBottom = barsGroup.maxOf { it.bottom }
                                val groupRect = RectF(groupLeft, groupTop, groupRight, groupBottom)
                                if (offset.x in groupRect.left..groupRect.right && offset.y in groupRect.top..groupRect.bottom) {
                                    selectedBar = null
                                    return@detectTapGestures
                                }
                            }
                            selectedBar = null
                            // loop through your bars and check if click inside rect
                            bars.forEach { barsGroup ->
                                val groupLeft = barsGroup.minOf { it.left }
                                val groupTop = barsGroup.minOf { it.top }
                                val groupRight = barsGroup.maxOf { it.right }
                                val groupBottom = barsGroup.maxOf { it.bottom }
                                val groupRect = RectF(groupLeft, groupTop, groupRight, groupBottom)
                                if (offset.x in groupRect.left..groupRect.right /*&& offset.y in groupRect.top..groupRect.bottom*/) {
                                    selectedBar = barsGroup
                                }
//                                    if (offset.x in bar.left..bar.right /*&& offset.y in bar.top..bar.bottom*/) {
//                                        selectedBar = bar
//                                    }
                            }
                        }
                    }) {
                val chartW = size.width
                val chartH = size.height
                val groupCount = groups.size
                val seriesCount = data.first().size

                val groupSlot = chartW / groupCount
                val groupWidth = groupSlot * (1f - groupSpacingFraction)
                val spacing = groupSlot * groupSpacingFraction
                val barWidth = groupWidth / seriesCount

                // --- Y grid + Y axis ticks ---
                for (i in 0..ySteps) {
                    val ratio = i / ySteps.toFloat()
                    val y = chartH - ratio * chartH

                    // grid line
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.7f),
                        start = Offset(0f, y),
                        end = Offset(chartW, y),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(10f, 10f), // 10px line, 10px gap
                            phase = 0f
                        )
                    )
                }

                // --- X axis line ---
                drawLine(
                    color = lineColor,
                    start = Offset(0f, chartH),
                    end = Offset(chartW, chartH),
                    strokeWidth = 2f,
                )

                // --- X axis ticks ---
                groups.forEachIndexed { g, _ ->
                    val center = g * groupSlot + groupSlot / 2
                    drawLine(
                        color = lineColor,
                        start = Offset(center, chartH),
                        end = Offset(center, chartH + 10f),
                        strokeWidth = 2f
                    )

                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.7f),
                        start = Offset(center, 0f),
                        end = Offset(center, chartH),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(10f, 10f), // 10px line, 10px gap
                            phase = 0f
                        )
                    )
                }


                // --- Bars ---
                data.forEachIndexed { g, seriesValues ->
                    val barsGroup = mutableListOf<BarInfo>()
                    seriesValues.forEachIndexed { s, pointInfo ->

                        val h = (pointInfo.value / maxValue).coerceIn(0f, 1f) * chartH
                        val left = g * groupSlot + spacing / 2f + s * barWidth
                        val cornerRadius = 2.dp.toPx()

                        // inside your Canvas draw loop
                        val path = Path().apply {
                            val radius =
                                min(cornerRadius, h / 2) // don’t let radius exceed half height

                            // Bottom-left
                            moveTo(left, chartH - 2f)

                            // Up left edge until rounded corner starts
                            lineTo(left, chartH - h + radius)

                            // Top-left corner arc
                            arcTo(
                                rect = Rect(
                                    left, chartH - h, left + 2 * radius, chartH - h + 2 * radius
                                ),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )

                            // Top edge line until before top-right corner
                            lineTo(left + barWidth * 0.85f - radius, chartH - h)

                            // Top-right corner arc
                            arcTo(
                                rect = Rect(
                                    left + barWidth * 0.85f - 2 * radius,
                                    chartH - h,
                                    left + barWidth * 0.85f,
                                    chartH - h + 2 * radius
                                ),
                                startAngleDegrees = 270f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )

                            // Down right edge
                            lineTo(left + barWidth * 0.85f, chartH - 2f)

                            // Close bottom
                            close()
                        }
                        if (h > 0f) {
                            drawPath(path, color = seriesColors[s])
                        }
                        barsGroup.add(
                            BarInfo(
                                label = pointInfo.xLabel,   // your x-axis group label
                                series = pointInfo.seriesName,  // your series name
                                value = pointInfo.value,        // bar value
                                left = left,
                                top = chartH - h,     // same as your bar top
                                right = left + barWidth * 0.85f,
                                bottom = chartH,       // bottom of chart
                                color = seriesColors[s]
                            )
                        )
                    }
                    bars.add(barsGroup)
                }
            }
        }

        // --- X-axis labels ---
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = leftAxisWidth, end = rightPadding)
                .horizontalScroll(scrollState)
                .width(totalWidth)
                .height(bottomAxisHeight),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            groups.forEach {
                Text(
                    text = it,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.width(groupSlotWidth),
                    color = lineColor
                )
            }
        }

        // --- Y axis line ---
        Canvas(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = topPadding, bottom = bottomAxisHeight + topPadding)
                .width(leftAxisWidth)
                .fillMaxHeight()
        ) {
            drawLine(
                color = lineColor,
                start = Offset(size.width, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )
        }

        // Y-axis tick marker
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .width(leftAxisWidth)
                .height(300.dp - bottomAxisHeight - topPadding)
                .padding(top = topPadding),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val chartW = size.width
                val chartH = size.height

                val yStepHeight = chartH / ySteps
                val labelPadding = 8.dp.toPx()

                for (i in 0..ySteps) {
                    val ratio = i / ySteps.toFloat()
                    val y = chartH - ratio * chartH
                    drawLine(
                        color = lineColor,
                        start = Offset(chartW - 10f, y),
                        end = Offset(chartW, y),
                        strokeWidth = 2f
                    )

                    // draw label (value)
                    drawContext.canvas.nativeCanvas.apply {
                        drawText(
                            formatGraphLabels(value = (i * (maxValue / ySteps)), maxValue = maxValue),
                            chartW - 30f, // align left
                            y + 6.sp.toPx() / 2, // vertical centering
                            Paint().apply {
                                textSize = 28f
                                textAlign = Paint.Align.RIGHT
                                color = lineColor.toArgb()
                            })
                    }
                }
            }
        }

        selectedBar?.let { bars ->
//            Box
            CustomElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isDarkTheme) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp
                ),
                modifier = Modifier
                    .offset(
//                        x = with(LocalDensity.current) { bar.left.toDp() },
                        x = with(LocalDensity.current) {
                            (bars.first().left - scrollState.value).toDp() + leftAxisWidth / 2.0f
                        },
                        y = with(LocalDensity.current) { bars.first().top.toDp() - 30.dp })
//                    .background(
//                        MaterialTheme.colorScheme.surface,
//                        shape = RoundedCornerShape(8.dp)
//                    )
//                    .shadow(2.dp)
//                    .padding(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    bars.firstOrNull()?.let { bar ->
                        Text(
                            bar.label, style = TextStyle(
                                fontSize = 10.sp,
                                fontFamily = primaryFontFamily,
                                color = if (isDarkTheme) Color.White else Color.Black
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    for (bar in bars) {
                        Text(
                            "${bar.series} : ${bar.value.toInt()}", style = TextStyle(
                                fontSize = 10.sp, fontFamily = primaryFontFamily, color = bar.color
                            )
                        )
                    }
                }
            }
        }
    }
}

data class PointData(val xLabel: String, val yValue: Float)
data class BarChartData(
    val title: String,
    val data: List<PointData>,
    val color: Color,
    val infoTitle: String,
)

private data class ChartLegend(val title: String, val color: Color)

private data class BarInfo(
    val label: String,
    val series: String,
    val value: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val color: Color,
)