package com.example.weatec.features.dashboard.presentation.dashboard

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.CurrentUser
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.presentation.AppDropdown
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.drawer.presentation.DrawerController
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import com.example.weatec.core.presentation.Loader
import androidx.compose.ui.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rotate
import androidx.compose.ui.platform.LocalDensity

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onSearchUserClick: (String) -> Unit,
    onOpenIncidentsClick: () -> Unit,
    onViewCommentsClick: () -> Unit,
    onOpenLocalIncidents: (String) -> Unit,
) {

    val dashboardState by viewModel.dashboardState.collectAsState()
    val user by AppState.currentUser.collectAsState()

    val context = LocalContext.current as ComponentActivity
    val isDarkTheme = isSystemInDarkTheme()
    val surfaceColor = MaterialTheme.colorScheme.surface.toArgb()


    DisposableEffect(Unit) {
        context.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(
                surfaceColor
            ) else SystemBarStyle.light(surfaceColor, surfaceColor)
        )
        onDispose {
            context.enableEdgeToEdge(
                statusBarStyle = if (isDarkTheme) SystemBarStyle.dark(
                    surfaceColor
                ) else SystemBarStyle.light(
                    android.graphics.Color.WHITE,
                    android.graphics.Color.WHITE
                ),
                navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(
                    surfaceColor
                ) else SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb())
            )
        }
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                SearchUserView(
                    viewModel,
                    onSearchUserClick = { name -> onSearchUserClick(name) })

                WelcomeBanner(user = user)

            }
        }

        LazyColumn(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            item {
                IncidentOptions(state = dashboardState, onOpenLocalIncidents)
            }
            item {
                UnreviewedIncidentReport(viewModel, state = dashboardState)
            }

            item {
                AppFilledButton(
                    Modifier.fillMaxWidth(),
                    stringResource(id = R.string.open_incidents),
                ) {
                    onOpenIncidentsClick()
                }
            }

            item {
                CommentsHeaderView(onViewCommentsClick)
            }

            if (dashboardState.commentsState == DataState.Loading) {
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
            } else {
                items(dashboardState.commentsList) { item ->
                    CommentCard(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
            item {
                val exampleData = listOf(0.2f, 0.4f, 0.1f, 0.3f, 0.7f, 0.6f, 0.9f, 1.0f, 0.8f, 0.5f, 0.3f, 0.6f)

                Column(Modifier.fillMaxWidth().height(400.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    MonthlyLineGraph(data = exampleData)
                }
                Spacer(modifier = Modifier.padding(5.dp))
            }
        }
    }

}

@Composable
private fun CommentsHeaderView(onViewCommentsClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(id = R.string.comments_header), style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            AppTextButton(
                text = stringResource(id = R.string.view_more),
                onClick = {
                    onViewCommentsClick()
                }
            )

        }

    }
}

@Composable
private fun CommentCard(item: CommentData) {
    var isExpanded by remember { mutableStateOf(false) }

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                item.comment ?: "",
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                )
            )
            if ((item.comment?.length ?: 0) > 200) {
                Text(
                    text = if (isExpanded) stringResource(R.string.show_less) else stringResource(R.string.read_more),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier,
                    text = item.name ?: "",
                    icon = painterResource(id = R.drawable.ic_name)
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = item.commentId.toString(),
                    icon = painterResource(id = R.drawable.comment_id)
                )
            }
        }
    }
}

@Composable
private fun WelcomeBanner(user: CurrentUser?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Text(
            "Hello ${user?.name ?: ""}!", modifier = Modifier.padding(16.dp), style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun SearchUserView(viewModel: DashboardViewModel, onSearchUserClick: (String) -> Unit) {

    val drawerController = LocalDrawerController.current

    NavBar(
        background = MaterialTheme.colorScheme.tertiaryContainer,
        showDivider = false,
        leftIcon = painterResource(id = R.drawable.hamburger),
        leftIconTint = Color.White,
        onLeftClick = {
            drawerController.open()
        },
        rightView = {
            val focusManager = LocalFocusManager.current
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                SearchTextField(
                    modifier = Modifier.weight(1f),
                    viewModel.userSearchQuery.value,
                    { viewModel.userSearchQuery.value = it },
                    placeholder = stringResource(id = R.string.search_user),
                )

                ActionButton(
                    "Search",
                    enabled = !viewModel.userSearchQuery.value.isEmpty()
                ) {
                    onSearchUserClick(viewModel.userSearchQuery.value)
                    focusManager.clearFocus()
                    viewModel.onSearchClick()
                }
            }
        }
    )

}

@Composable
private fun IncidentOptions(state: DashboardState, onOpenIncidents: (String) -> Unit) {

    CustomElevatedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.padding_cards_content)),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.waiting_wmrc),
                icon = R.drawable.dash_wmrc,
                badge = state.statusWiseIncidents?.waitingForWMRCCount ?: 0
            ) {
                onOpenIncidents("WaitingForWMRC")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.waiting_deacon),
                icon = R.drawable.dash_deacon,
                badge = state.statusWiseIncidents?.waitingForDeaconCount ?: 0
            ) {
                onOpenIncidents("WaitingForDeacon")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.waiting_admin),
                icon = R.drawable.dash_admin,
                badge = state.statusWiseIncidents?.waitingForAdminCount ?: 0
            ) {
                onOpenIncidents("WaitingForAdmin")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.unreviewed_flags),
                icon = R.drawable.dash_flags,
                badge = state.statusWiseIncidents?.openCount ?: 0
            ) {
                onOpenIncidents("OPEN")
            }
            SelectableButton(
                modifier = Modifier,//.weight(1f),
                text = stringResource(id = R.string.awaiting_comments),
                icon = R.drawable.dash_comments,
                badge = state.statusWiseIncidents?.awaitingUserCommentCount ?: 0
            ) {
                onOpenIncidents("AwaitingUserComment")
            }
        }
    }

}

@Composable
private fun UnreviewedIncidentReport(viewModel: DashboardViewModel, state: DashboardState) {
    val isDarkTheme = isSystemInDarkTheme()
    val color =
        if (isDarkTheme) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
    CustomElevatedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
        ) {
            Text(
                stringResource(id = R.string.unreviewed_incident_reports), style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = color
                ), modifier = Modifier
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                AppDropdown(
                    options = state.unreviewedFilterUsersList,
                    selectedOption = viewModel.incidentReportSelectedUser.value,
                    onOptionSelected = { viewModel.incidentReportSelectedUser.value = it },
                    getLabel = { it.name ?: "" },
                    placeholder = stringResource(id = R.string.select_placeholder),
                    modifier = Modifier.weight(1f),
                    height = 40.dp,
                    borderColor = color,
                    backgroundColor = Color.Transparent,
                    textStyle = TextStyle(
                        color = color,
                        fontSize = 12.sp
                    ),
                    placeholderTextStyle = TextStyle(
                        color = color,
                        fontSize = 12.sp
                    ),
                    isLoading = state.unreviewedFilterUsersState == DataState.Loading,
                    onClearDropDown = {},
                )

                ActionButton(
                    stringResource(id = R.string.view_reports),
                    MaterialTheme.colorScheme.primaryContainer,
                    viewModel.incidentReportSelectedUser.value != null
                ) {
                    viewModel.onViewReportClick()
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    fillColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val color =
        if (isDarkTheme) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
    OutlinedButton(
        onClick,
        modifier = Modifier.height(30.dp),
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fillColor,
            disabledContainerColor = fillColor.copy(0.3f)
        ),
        border = BorderStroke(
            0.5.dp,
            if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(
                0.3f
            )
        ),
    ) {
        Text(
            text, style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                color = if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(
                    0.3f
                )
            )
        )
    }
}
//8th
@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float> // Must be size 12
) {
    require(data.size == 12) { "Data must contain exactly 12 values (one for each month)" }

    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
        textAlign = android.graphics.Paint.Align.RIGHT
    }

    val cellWidth = 80.dp
    val graphHeight = 340.dp
    val yAxisLabelWidth = 40.dp

    val canvasWidth = with(LocalDensity.current) { yAxisLabelWidth + (cellWidth * 12) + 1.dp }

    Box(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .height(graphHeight)
    ) {
        Canvas(
            modifier = Modifier
                .width(canvasWidth)
                .height(graphHeight)
        ) {
            val spacing = 30.dp.toPx()
            val graphBottom = size.height - spacing
            val graphHeightPx = graphBottom - spacing
            val yRange = 1f

            val xStep = cellWidth.toPx()
            val xOffset = yAxisLabelWidth.toPx()
            val graphRight = xOffset + 12 * xStep

            // Y-axis grid lines and labels
            ySteps.forEach { value ->
                val y = graphBottom - (value / yRange * graphHeightPx)

                // Grid line
                drawLine(
                    color = Color.LightGray,
                    start = Offset(xOffset, y),
                    end = Offset(graphRight, y),
                    strokeWidth = 1.dp.toPx()
                )

                // Y-axis label
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", value),
                    xOffset - 10f,
                    y + 10f,
                    labelPaint
                )
            }

            // Vertical lines between months
            for (i in 0..months.size) {
                val x = xOffset + i * xStep
                drawLine(
                    color = Color.LightGray,
                    start = Offset(x, spacing),
                    end = Offset(x, graphBottom),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Right border line at end of December
            val decRightX = xOffset + 12 * xStep - 0.5f // draw inside canvas
            drawLine(
                color = Color.LightGray,
                start = Offset(decRightX, spacing),
                end = Offset(decRightX, graphBottom),
                strokeWidth = 1.dp.toPx()
            )

            // Bottom border line
            drawLine(
                color = Color.LightGray,
                start = Offset(xOffset, graphBottom),
                end = Offset(decRightX, graphBottom),
                strokeWidth = 1.dp.toPx()
            )

            // Data points centered between month lines
            val points = data.mapIndexed { index, value ->
                val x = xOffset + (index + 0.5f) * xStep
                val y = graphBottom - (value / yRange * graphHeightPx)
                Offset(x, y)
            }

            // Connecting lines
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = Color.Blue,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3.dp.toPx()
                )
            }

            // Dots and data values
            points.forEachIndexed { index, point ->
                drawCircle(
                    color = Color.Red,
                    radius = 5.dp.toPx(),
                    center = point
                )
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", data[index]),
                    point.x,
                    point.y - 15f,
                    labelPaint
                )
            }

            // Tilted month labels centered between lines
            months.forEachIndexed { index, month ->
                val x = xOffset + (index + 0.5f) * xStep
                drawIntoCanvas { canvas ->
                    canvas.save()
                    canvas.rotate(
                        degrees = -45f,
                        pivotX = x,
                        pivotY = size.height
                    )
                    canvas.nativeCanvas.drawText(
                        month,
                        x,
                        size.height,
                        labelPaint
                    )
                    canvas.restore()
                }
            }
        }
    }
}


//7th
/*@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float> // Must be of size 12
) {
    require(data.size == 12) { "Data must contain exactly 12 values (one for each month)" }

    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
        textAlign = android.graphics.Paint.Align.RIGHT
    }

    val cellWidth = 80.dp
    val graphHeight = 340.dp
    val totalWidth = cellWidth * months.size
    val yAxisLabelWidth = 40.dp

    Box(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .height(graphHeight)
    ) {
        Canvas(
            modifier = Modifier
                .width(totalWidth + yAxisLabelWidth)
                .height(graphHeight)
                .padding(horizontal = 10.dp)
        ) {
            val spacing = 30.dp.toPx()
            val graphTop = spacing
            val graphBottom = size.height - spacing
            val graphHeightPx = graphBottom - graphTop
            val yRange = 1f

            val xStep = cellWidth.toPx()
            val xOffset = yAxisLabelWidth.toPx() // Leave space for Y-axis labels

            // Y-axis grid lines and labels
            ySteps.forEach { value ->
                val y = graphBottom - (value / yRange * graphHeightPx)

                // Grid line across entire graph width
                drawLine(
                    color = Color.LightGray,
                    start = Offset(xOffset, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )

                // Label
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", value),
                    xOffset - 10f, // small padding between label and graph
                    y + 10f,
                    labelPaint
                )
            }

            // Vertical lines at month boundaries (13 lines for 12 cells)
            for (i in 0..months.size) {
                val x = xOffset + i * xStep
                drawLine(
                    color = Color.LightGray,
                    start = Offset(x, graphTop),
                    end = Offset(x, graphBottom),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Data points centered between vertical lines
            val points = data.mapIndexed { index, value ->
                val x = xOffset + (index + 0.5f) * xStep
                val y = graphBottom - (value / yRange * graphHeightPx)
                Offset(x, y)
            }

            // Connecting lines
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = Color.Blue,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3.dp.toPx()
                )
            }

            // Circular dots and value labels
            points.forEachIndexed { index, point ->
                drawCircle(
                    color = Color.Red,
                    radius = 5.dp.toPx(),
                    center = point
                )
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", data[index]),
                    point.x,
                    point.y - 15f,
                    labelPaint
                )
            }

            // Month labels centered between lines and tilted
            months.forEachIndexed { index, month ->
                val x = xOffset + (index + 0.5f) * xStep
                drawIntoCanvas { canvas ->
                    canvas.save()
                    canvas.rotate(
                        degrees = -45f,
                        pivotX = x,
                        pivotY = size.height
                    )
                    canvas.nativeCanvas.drawText(
                        month,
                        x,
                        size.height,
                        labelPaint
                    )
                    canvas.restore()
                }
            }
        }
    }
}*/

//6th
/*@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float>
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
        textAlign = android.graphics.Paint.Align.CENTER
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp)
            .padding(horizontal = 0.dp)
    ) {
        val spacing = 0.dp.toPx()
        val graphTop = spacing
        val graphBottom = size.height - spacing
        val graphHeight = graphBottom - graphTop
        val totalSlots = months.size
        val slotWidth = (size.width - spacing * 2) / totalSlots
        val yRange = 1f

        // 1. Draw vertical lines at start of each slot (13 lines for 12 months)
        for (i in 0..totalSlots) {
            val x = spacing + i * slotWidth
            drawLine(
                color = Color.LightGray,
                start = Offset(x, graphTop),
                end = Offset(x, graphBottom),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 2. Y-axis grid lines and labels
        ySteps.forEach { value ->
            val y = graphBottom - (value / yRange * graphHeight)
            drawLine(
                color = Color.LightGray,
                start = Offset(spacing, y),
                end = Offset(size.width - spacing, y),
                strokeWidth = 1.dp.toPx()
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", value),
                0f,
                y + 10f,
                labelPaint
            )
        }

        // 3. Data points and lines (centered in each slot)
        val points = data.mapIndexed { index, value ->
            val x = spacing + (index + 0.5f) * slotWidth
            val y = graphBottom - (value / yRange * graphHeight)
            Offset(x, y)
        }

        for (i in 0 until points.size - 1) {
            drawLine(
                color = Color.Blue,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
        }

        points.forEachIndexed { index, point ->
            // Draw dot
            drawCircle(
                color = Color.Red,
                radius = 5.dp.toPx(),
                center = point
            )
            // Draw value label above the dot
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", data[index]),
                point.x,
                point.y - 10f,
                labelPaint
            )
        }

        // 4. Draw tilted month labels centered in slot
        months.forEachIndexed { index, month ->
            val x = spacing + (index + 0.5f) * slotWidth
            drawIntoCanvas { canvas ->
                canvas.save()
                canvas.rotate(
                    degrees = -45f,
                    pivotX = x,
                    pivotY = size.height
                )
                canvas.nativeCanvas.drawText(
                    month,
                    x,
                    size.height,
                    labelPaint
                )
                canvas.restore()
            }
        }
    }
}*/

////5th
//@Composable
//fun MonthlyLineGraph(
//    modifier: Modifier = Modifier,
//    data: List<Float> // Must be size 12
//) {
//    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
//        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
//    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)
//
//    val labelPaint = Paint().asFrameworkPaint().apply {
//        isAntiAlias = true
//        textSize = 28f
//        color = android.graphics.Color.BLACK
//        textAlign = android.graphics.Paint.Align.CENTER
//    }
//
//    Canvas(
//        modifier = modifier
//            .fillMaxWidth()
//            .height(340.dp)
//            .padding(horizontal = /*16*/5.dp)
//    ) {
//        val spacing = /*50*/20.dp.toPx()
//        val graphTop = spacing
//        val graphBottom = size.height - spacing
//        val graphHeight = graphBottom - graphTop
//        val xStep = (size.width - spacing) / (months.size - 1)
//        val yRange = 1f
//
//        // 1. Draw graph border
//        drawRect(
//            color = Color.Black,
//            topLeft = Offset(spacing, graphTop),
//            size = androidx.compose.ui.geometry.Size(
//                width = size.width - spacing,
//                height = graphHeight
//            ),
//            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
//        )
//
//        // 2. Y-axis grid lines and labels
//        ySteps.forEach { value ->
//            val y = graphBottom - (value / yRange * graphHeight)
//            drawLine(
//                color = Color.LightGray,
//                start = Offset(spacing, y),
//                end = Offset(size.width, y),
//                strokeWidth = 1.dp.toPx()
//            )
//            drawContext.canvas.nativeCanvas.drawText(
//                String.format("%.1f", value),
//                0f,
//                y + 10f,
//                labelPaint
//            )
//        }
//
//        // 3. X-axis vertical lines between months
//        for (i in 0 until months.size - 1) {
//            val x1 = spacing + i * xStep
//            val x2 = spacing + (i + 1) * xStep
//            val midX = (x1 + x2) / 2
//            drawLine(
//                color = Color.LightGray,
//                start = Offset(midX, graphTop),
//                end = Offset(midX, graphBottom),
//                strokeWidth = 1.dp.toPx()
//            )
//        }
//
//        // 4. Data points
//        val points = data.mapIndexed { index, value ->
//            val x = spacing + index * xStep
//            val y = graphBottom - (value / yRange * graphHeight)
//            Offset(x, y)
//        }
//
//        // 5. Connecting lines
//        for (i in 0 until points.size - 1) {
//            drawLine(
//                color = Color.Blue,
//                start = points[i],
//                end = points[i + 1],
//                strokeWidth = 3.dp.toPx()
//            )
//        }
//
//        // 6. Points
//        points.forEach {
//            drawCircle(
//                color = Color.Red,
//                radius = 5.dp.toPx(),
//                center = it
//            )
//        }
//
//        // 7. Tilted month labels
//        months.forEachIndexed { index, month ->
//            val x = spacing + index * xStep
//            drawIntoCanvas { canvas ->
//                canvas.save()
//                canvas.rotate(
//                    degrees = -45f,
//                    pivotX = x,
//                    pivotY = size.height
//                )
//                canvas.nativeCanvas.drawText(
//                    month,
//                    x,
//                    size.height,
//                    labelPaint
//                )
//                canvas.restore()
//            }
//        }
//    }
//}


//4th
/*@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float> // Must be size 12
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
        textAlign = android.graphics.Paint.Align.CENTER
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .padding(horizontal = /*16*/1.dp)
    ) {
        val spacing = /*50*/25.dp.toPx()
        val graphHeight = size.height - spacing * 2f
        val xStep = (size.width - spacing) / (months.size - 1)
        val yRange = 1f

        // Y-axis grid and labels
        ySteps.forEach { value ->
            val y = graphHeight - (value / yRange * graphHeight) + spacing
            drawLine(
                color = Color.LightGray,
                start = Offset(spacing, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", value),
                0f,
                y + 10f,
                labelPaint
            )
        }

        // X-axis vertical lines between months
        for (i in 0 until months.size - 1) {
            val x1 = spacing + i * xStep
            val x2 = spacing + (i + 1) * xStep
            val midX = (x1 + x2) / 2
            drawLine(
                color = Color.LightGray,
                start = Offset(midX, spacing),
                end = Offset(midX, graphHeight + spacing),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Draw data points
        val points = data.mapIndexed { index, value ->
            val x = spacing + index * xStep
            val y = graphHeight - (value / yRange * graphHeight) + spacing
            Offset(x, y)
        }

        // Draw connecting lines
        for (i in 0 until points.size - 1) {
            drawLine(
                color = Color.Blue,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
        }

        // Draw points
        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 5.dp.toPx(),
                center = it
            )
        }

        // Draw tilted month labels
        months.forEachIndexed { index, month ->
            val x = spacing + index * xStep
            drawIntoCanvas { canvas ->
                canvas.save()
                canvas.rotate(
                    degrees = -45f,
                    pivotX = x,
                    pivotY = size.height
                )
                canvas.nativeCanvas.drawText(
                    month,
                    x,
                    size.height,
                    labelPaint
                )
                canvas.restore()
            }
        }
    }
}*/

//3rd
/*@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float> // Must be size 12
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
        textAlign = android.graphics.Paint.Align.CENTER
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = 16.dp)
    ) {
        val spacing = 50.dp.toPx()
        val graphHeight = size.height - spacing * 1.5f
        val xStep = (size.width - spacing) / (months.size - 1)
        val yRange = 1f

        // Y-axis grid and labels
        ySteps.forEach { value ->
            val y = graphHeight - (value / yRange * graphHeight) + 10f
            drawLine(
                color = Color.LightGray,
                start = Offset(spacing, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", value),
                0f,
                y,
                labelPaint
            )
        }

        // X-axis vertical lines between months
        for (i in 0 until months.size - 1) {
            val x1 = spacing + i * xStep
            val x2 = spacing + (i + 1) * xStep
            val midX = (x1 + x2) / 2
            drawLine(
                color = Color.LightGray,
                start = Offset(midX, 0f),
                end = Offset(midX, graphHeight),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Draw data points
        val points = data.mapIndexed { index, value ->
            val x = spacing + index * xStep
            val y = graphHeight - (value / yRange * graphHeight)
            Offset(x, y)
        }

        // Draw connecting lines
        for (i in 0 until points.size - 1) {
            drawLine(
                color = Color.Blue,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
        }

        // Draw points
        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 5.dp.toPx(),
                center = it
            )
        }

        // Draw X-axis month labels
        months.forEachIndexed { index, month ->
            val x = spacing + index * xStep
            drawContext.canvas.nativeCanvas.drawText(
                month,
                x,
                size.height,
                labelPaint
            )
        }
    }
}*/

//2nd
/*@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float> // Must be size 12
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val labelPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
        textAlign = android.graphics.Paint.Align.CENTER
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = 16.dp)
    ) {
        val spacing = 50.dp.toPx()
        val graphHeight = size.height - spacing * 1.5f
        val xStep = (size.width - spacing) / (months.size - 1)
        val yRange = 1f - 0f

        // Y-Axis grid and labels
        ySteps.forEach { value ->
            val y = graphHeight - (value / yRange * graphHeight) + 10f
            drawLine(
                color = Color.LightGray,
                start = Offset(spacing, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", value),
                0f,
                y,
                labelPaint
            )
        }

        // Draw data points and lines
        val points = data.mapIndexed { index, value ->
            val x = spacing + index * xStep
            val y = graphHeight - (value / yRange * graphHeight)
            Offset(x, y)
        }

        // Draw lines
        for (i in 0 until points.size - 1) {
            drawLine(
                color = Color.Blue,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
        }

        // Draw points
        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 5.dp.toPx(),
                center = it
            )
        }

        // Draw X-axis month labels
        months.forEachIndexed { index, month ->
            val x = spacing + index * xStep
            drawContext.canvas.nativeCanvas.drawText(
                month,
                x,
                size.height,
                labelPaint
            )
        }
    }
}*/

//1st
/*@Composable
fun MonthlyLineGraph(
    modifier: Modifier = Modifier,
    data: List<Float> // should be size 12 (one for each month)
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val ySteps = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    val spacing = 50.dp
    val textPaint = Paint().asFrameworkPaint().apply {
        isAntiAlias = true
        textSize = 28f
        color = android.graphics.Color.BLACK
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(16.dp)
    ) {
        val xStep = (size.width - spacing.toPx()) / (months.size - 1)
        val yMax = 1f
        val yMin = 0f
        val yRange = yMax - yMin

        // Draw Y Axis
        ySteps.forEach { value ->
            val y = size.height - spacing.toPx() - (value - yMin) / yRange * (size.height - spacing.toPx() * 1.5f)
            drawLine(
                color = Color.LightGray,
                start = Offset(spacing.toPx(), y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", value),
                0f,
                y + 10,
                textPaint
            )
        }

        // Draw X Axis
        months.forEachIndexed { index, month ->
            val x = spacing.toPx() + index * xStep
            drawContext.canvas.nativeCanvas.drawText(
                month,
                x - 25f,
                size.height,
                textPaint
            )
        }

        // Draw Data Line
        val points = data.mapIndexed { index, value ->
            val x = spacing.toPx() + index * xStep
            val y = size.height - spacing.toPx() - (value - yMin) / yRange * (size.height - spacing.toPx() * 1.5f)
            Offset(x, y)
        }

        for (i in 0 until points.size - 1) {
            drawLine(
                color = Color.Blue,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
        }

        // Draw Points
        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 5.dp.toPx(),
                center = it
            )
        }
    }
}*/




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
            DashboardScreen(
                onSearchUserClick = {},
                onOpenIncidentsClick = {},
                onViewCommentsClick = {},
                onOpenLocalIncidents = {})
        }
    }
}