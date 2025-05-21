package com.example.weatec.features.incidents.presentation.incident_details_screen

import android.R.attr.shadowColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.presentation.incident_comments_screen.CommentCard
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily


@Composable
fun IncidentDetailsScreen(
    viewModel: IncidentDetailsViewModel,
    onBackClick: () -> Unit = {},
    onIncidentLogsClick: () -> Unit = {},
    onIncidentCommentsClick: () -> Unit = {},
    onEventLogsClick: () -> Unit = {},
    onEventClick: () -> Unit = {},
) {

    val tintColor = LocalColors.current.textFieldHint

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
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
                IconAndTextRow(
                    modifier = Modifier,
                    text = viewModel.incident.score,
                    icon = painterResource(id = R.drawable.ic_flag),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        })

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            item {}

            item {
                IncidentImage(viewModel.incident, tintColor)
            }

            item {
                IncidentInfoCard(viewModel.incident, tintColor)
            }

            item {
                IncidentDescription(viewModel.incident, tintColor)
            }

            item {
                EventLogCard(tintColor, onEventLogsClick, onEventClick)
            }

            item {
                EventLogCard(tintColor, onEventLogsClick, onEventClick)
            }

            item {
                CommentsView()
            }

            item {
                ActionsView(tintColor, onIncidentCommentsClick)
            }

            item {
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    AppOutlinedFilledButton(
                        text = stringResource(R.string.incident_logs),
                        modifier = Modifier.weight(1f)
                    ) {
                        onIncidentLogsClick()
                    }
                    AppOutlinedFilledButton(
                        text = stringResource(R.string.next_incident),
                        modifier = Modifier.weight(1f)
                    ) { }
                }
            }

            item {}
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionsView(tintColor: Color, onIncidentCommentsClick: () -> Unit = {}) {
    val titleStyle = TextStyle(
        fontFamily = primaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = tintColor
    )
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Add Comment", style = titleStyle
                )

//                AppOutlinedFilledButton(
//                    text = "View Comments",
//                    modifier = Modifier.height(30.dp),
//                    contentPadding = PaddingValues(vertical = 0.dp, horizontal = 8.dp),
//                    textStyle = MaterialTheme.typography.bodySmall,
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = tintColor,
//                        containerColor = Color.Transparent,
//                    ),
//                    border = BorderStroke(
//                        width = 1.dp,
//                        color = tintColor,
//                    )
//                ) {
//                    onIncidentCommentsClick()
//                }
            }

            val notes = remember { mutableStateOf("") }

            AppTextField(
                notes.value,
                { notes.value = it },
                height = 190.dp,
                multiLine = true,
                borderColor = tintColor,
                textStyle = TextStyle(
                    fontSize = 12.sp,
                    color = tintColor
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.weight(3f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("1", "2", "3", "4").forEach { index ->
                        AppOutlinedFilledButton(
                            text = index,
                            modifier = Modifier.size(30.dp),
                            contentPadding = PaddingValues(vertical = 0.dp, horizontal = 8.dp),
                            textStyle = MaterialTheme.typography.bodySmall,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = tintColor,
                                containerColor = Color.Transparent,
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = tintColor,
                            )
                        ) {

                        }
                    }

                    OutlinedButton(
                        modifier = Modifier.size(30.dp),
                        onClick = {},
                        shape = RoundedCornerShape(dimensionResource(R.dimen.padding_8)),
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
                        }
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Text(
                "Select Recipient", style = titleStyle
            )

            val recipients = listOf(
                "Email To Primary",
                "Email To Secondary",
                "Email To Deacon",
                "Email To WMRC",
                "Email To Weatec Deacon",
                "Email To Alt Contact",
                "Include Incident Report"
            )

            var recipientResponse = remember { mutableStateListOf("") }

            recipients.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        AppCheckbox(
                            recipientResponse.contains(item),
                            onCheckedChange = { check ->
                                if (check) {
                                    recipientResponse.add(item)
                                } else {
                                    recipientResponse.remove(item)
                                }
                            },
                            label = item,
                            colors = CheckboxDefaults.colors(
                                checkedColor = tintColor,
                                uncheckedColor = tintColor,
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

            SaveButton()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SaveButton() {

    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        "Awaiting User",
        "Awaiting WMRC",
        "Need Rule Adjust",
        "Awaiting Admin",
        "Awaiting Deacon",
        "Adjust Score",
        "Close",
    )

    ExposedDropdownMenuBox(
        expanded = expanded, onExpandedChange = { expanded = !expanded }
    ) {
        TonalButton(
            onClick = { },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .height(dimensionResource(id = R.dimen.button_large_height)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .wrapContentWidth()
                        .align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ArrowDropDown,
                        modifier = Modifier.size(24.dp),
                        contentDescription = "drawable_icons",
                        tint = MaterialTheme.colorScheme.surface
                    )
                }
                Text(
                    text = stringResource(R.string.send_and_save),
                    color = MaterialTheme.colorScheme.surface,
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.W700)
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = {
                    expanded = false
                })
            }
        }
    }
}

@Composable
private fun IncidentImage(incident: Incident, tintColor: Color) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            if (incident.image != null) {
                AsyncImage(
                    model = incident.image,
                    contentDescription = "Sample image",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painterResource(R.drawable.ic_alert),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = tintColor
                    )
                    Text(
                        "Image blocked Due To High Score",
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 10.sp,
                            color = tintColor
                        )
                    )
                }
            }

            Text(
                incident.name, style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tintColor
                )
            )
        }

    }
}

@Composable
private fun IncidentInfoCard(incident: Incident, tintColor: Color) {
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
                    incident.id,
                    painterResource(R.drawable.comment_id),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.createdAt,
                    icon = painterResource(R.drawable.ic_clock),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.userName,
                    painterResource(R.drawable.ic_name),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.createdAt,
                    icon = painterResource(R.drawable.tab_devices),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.congregation,
                    painterResource(R.drawable.ic_congregation),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.status,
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
        ) {
            Text(
                incident.description, style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 14.sp,
                    color = tintColor
                )
            )
        }
    }
}

@Composable
private fun CommentsView() {
    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd
        ) {
            AppOutlinedFilledButton(
                text = stringResource(R.string.view_comments),
                modifier = Modifier.fillMaxWidth()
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
                    icon, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                CommentCard(
                    CommentData(
                        comment = "Suggestions are based on your Web & App activity You can turn off Web & App Activity at any time. Suggestions are based on your Web & App activity You can turn off Web & App Activity at any time. Suggestions are based on your Web & App activity You can turn off Web & App Activity at any time.",
                        createdAt = "2024-08-30 18:09:06",
                        commentId = 123
                    )
                )
                CommentCard(CommentData(comment = "Comment", createdAt = "2024-08-30 18:09:06"))
            }
        }
    }
}

@Composable
private fun EventLogCard(tintColor: Color, onEventLogsClick: () -> Unit, onEventClick: () -> Unit) {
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
                            Text(
                                "https://google.com", style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tintColor
                                )
                            )
                            Text(
                                "This app was opened for 00:01:21 in the past 24 hours. This is a monitored app, per the Ever Accountable setting This app was opened for 00:01:21 in the past 24 hours. This is a monitored app, per the Ever Accountable setting",
                                style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontSize = 12.sp,
                                    color = tintColor
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row {
                            IconAndTextRow(
                                modifier = Modifier.weight(2f),
                                text = "750.0",
                                icon = painterResource(id = R.drawable.ic_flag),
                                tint = tintColor,
                                textStyle = TextStyle(
                                    color = tintColor
                                ),
                            )
                            IconAndTextRow(
                                modifier = Modifier.weight(3f),
                                text = "app_activity",
                                icon = painterResource(id = R.drawable.ic_info),
                                textStyle = TextStyle(
                                    color = tintColor
                                ),
                            )
                            IconAndTextRow(
                                modifier = Modifier.weight(4f),
                                text = "02-03-2025 11:59 PM",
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
                                    onEventClick()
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
                                onEventLogsClick()
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            expanded = !expanded
                        }, modifier = Modifier.width(30.dp)
                    ) {
                        Icon(
                            icon, contentDescription = null,
                            tint = tintColor
                        )
                    }
                }
            }
        }
//        if (expanded) {
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
            ) {
                TabRow(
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
                val rules = listOf("", "", "", "")
                val cats = listOf("", "")
                when (tabIndex) {
                    0 -> rules.forEachIndexed { index, item ->
                        Column {
                            RulesCard()
                            if (index < rules.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                            }
                        }
                    }

                    1 -> cats.forEachIndexed { index, item ->
                        CategoryCard()
                        if (index < cats.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                        }
                    }
                }

            }
        }
//        }
    }
}

@Composable
private fun RulesCard() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_cards_content)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "URL/Keyword",
                    text = "Unacceptable: web browser",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Created Date",
                    text = "03-11-2025 4:43 PM",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Rule Type",
                    text = "CATEGORY",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Max Points",
                    text = "760.0",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Total Points",
                    text = "760.0",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Times Seen",
                    text = "",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Points Type",
                    text = "ABSOLUTE",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category",
                    text = "",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Start Time",
                    text = "11:00 AM",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "End time",
                    text = "11:00 AM",
                )
            }

        }
    }

}

@Composable
private fun CategoryCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_cards_content)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category",
                    text = "ZV-Dynamic : ZVELO",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category Level",
                    text = "High Green",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category Weight",
                    text = "0.00",
                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        IncidentDetailsScreen(
            viewModel = IncidentDetailsViewModel(incident = Incident()),
            onBackClick = {})
    }
}