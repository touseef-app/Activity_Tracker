package com.example.weatec.features.usage_record.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.weatec.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.ui.theme.LocalColors

@Composable
fun UsageRecordCard(event: Event, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            Row(
                modifier = Modifier.drawBorder(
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

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Name",
                    text = event.extra?.appTitle ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Package Name",
                    text = event.extra?.appPackageName ?: "N/A",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Type",
                    text = event.type ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Unscorable",
                    text = event.unScoreAble ?: "",
                )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HeadingWithText(
                modifier = Modifier.fillMaxWidth(),
                headingText = "URL",
                text = event.url ?: "N/A",
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 2.dp),
                color = LocalColors.current.horizontalDivider,
                thickness = 1.0.dp
            )

//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
            Row(
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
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