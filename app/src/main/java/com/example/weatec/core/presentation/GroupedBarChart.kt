package com.example.weatec.core.presentation

import android.R.attr.value
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.weatec.ui.theme.primaryFontFamily
import kotlin.math.min

@Composable
fun GroupedBarChart(
    chartData: List<BarChartData>,
) {

    val legends = chartData.map { ChartLegend(it.title, it.color) }

    Column {
        ScrollableGroupBarChart(
            chartData = chartData,
            maxValue = 2000f,
        )

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround
        ) {
            legends.forEach {
                ChartLegendLabel(it.title, it.color)
            }
        }
    }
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
            list.add(PointInfo(seriesName = chartData[j].title, xLabel = chartData[j].data[i].xLabel, value = chartData[j].data[i].yValue))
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

    var selectedBar by remember { mutableStateOf<BarInfo?>(null) }
    val bars = remember { mutableStateListOf<BarInfo>() }
    val isDarkTheme = isSystemInDarkTheme()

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
                            if (selectedBar != null && (offset.x in selectedBar!!.left..selectedBar!!.right && offset.y in selectedBar!!.top..selectedBar!!.bottom)) {
                                selectedBar = null
                                return@detectTapGestures
                            }
                            selectedBar = null
                            // loop through your bars and check if click inside rect
                            bars.forEach { bar ->
                                if (offset.x in bar.left..bar.right && offset.y in bar.top..bar.bottom) {
                                    selectedBar = bar
                                }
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
                        drawPath(path, color = seriesColors[s])

                        bars.add(
                            BarInfo(
                                label = pointInfo.xLabel,   // your x-axis group label
                                series = pointInfo.seriesName,  // your series name
                                value = pointInfo.value,        // bar value
                                left = left,
                                top = chartH - h,     // same as your bar top
                                right = left + barWidth * 0.85f,
                                bottom = chartH       // bottom of chart
                            )
                        )
//
//                        drawRoundRect(
//                            color = seriesColors[s],
//                            topLeft = Offset(left, chartH - h),
//                            size = Size(barWidth * 0.85f, h),
//                            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
//                        )
                    }
                }
            }
        }

//        // --- Y-axis labels ---
//        Column(
//            modifier = Modifier
//                .align(Alignment.TopStart)
//                .padding(top = topPadding)
//                .width(leftAxisWidth)
//                .padding(end = 4.dp)
//                .fillMaxHeight()
//                .padding(bottom = bottomAxisHeight + topPadding).background(Color.Red.copy(0.5f)),
//            verticalArrangement = Arrangement.SpaceBetween
//        ) {
//            for (i in ySteps downTo 0) {
//                val v = (i * (maxValue / ySteps)).toInt()
//                Text(
//                    text = v.toString(),
//                    fontSize = 11.sp,
//                    color = lineColor,
//                    textAlign = TextAlign.End,
//                    modifier = Modifier.fillMaxWidth().background(Color.Blue.copy(0.5f))
//                )
//            }
//        }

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
                            (i * (maxValue / ySteps)).toInt().toString(),
                            chartW - 30f, // align left
                            y + 6.sp.toPx() / 2, // vertical centering
                            android.graphics.Paint().apply {
                                textSize = 28f
                                textAlign = android.graphics.Paint.Align.RIGHT
                                color = lineColor.toArgb()
                            })
                    }
                }
            }
        }

        selectedBar?.let { bar ->
            Box(
                modifier = Modifier
                    .offset(
                        x = with(LocalDensity.current) { bar.left.toDp() },
                        y = with(LocalDensity.current) { bar.top.toDp() - 30.dp })
                    .background(MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp))
                    .padding(2.dp)
            ) {
                Text(
                    text = "${bar.label}\n${bar.series} : ${bar.value}",
                    color = if (isDarkTheme) Color.White else Color.Black,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

data class PointData(val xLabel: String, val yValue: Float)
data class BarChartData(val title: String, val data: List<PointData>, val color: Color)

private data class ChartLegend(val title: String, val color: Color)

private data class BarInfo(
    val label: String,
    val series: String,
    val value: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)