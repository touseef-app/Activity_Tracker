package com.weatec.weatecportalv3.features.usage_record.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.weatec.weatecportalv3.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UsageRecordCard(event: Event, onClick: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_10))
        ) {
            Row(
                modifier = Modifier.Companion.drawBorder(
                    SideBorder.BOTTOM, LocalColors.current.horizontalDivider
                ),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = event.title ?: "",
                    icon = null,
                    textStyle = TextStyle(
                        fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                    ),
                    maxLines = 2
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = event.score ?: "",
                    icon = painterResource(id = R.drawable.ic_flag),
                    tint = MaterialTheme.colorScheme.onSurface,
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                )
            }

            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                event.extra?.appTitle?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "App Name",
                        text = it,
                    )
                }
                event.extra?.appPackageName?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "App Package Name",
                        text = it,
                    )
                }
                event.type?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Type",
                        text = it,
                    )
                }
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Unscorable",
                    text = event.unScoreAble,
                )
            }

            if (event.url != null) {
                Column {
                    var isOverflow by remember { mutableStateOf(false) }
                    HeadingWithText(
                        modifier = Modifier.fillMaxWidth(),
                        headingText = "URL",
                        text = event.url,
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
            }

//            HorizontalDivider(
//                modifier = Modifier.padding(horizontal = 2.dp),
//                color = LocalColors.current.horizontalDivider,
//                thickness = 1.0.dp
//            )

            Row(
                modifier = Modifier.fillMaxWidth()
                    .drawBorder(SideBorder.TOP, LocalColors.current.horizontalDivider),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = event.userName ?: "",
                    icon = painterResource(R.drawable.ic_name),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = if (event.createdAt != null) formatDateString(
                        event.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "N/A",
                    icon = painterResource(R.drawable.ic_clock),
                )
            }
        }
    }
}