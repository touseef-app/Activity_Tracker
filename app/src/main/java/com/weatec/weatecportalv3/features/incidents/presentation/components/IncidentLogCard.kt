package com.weatec.weatecportalv3.features.incidents.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.incidents.data.IncidentLog
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun IncidentLogCard(logData: IncidentLog) {
    var isExpanded by remember { mutableStateOf(false) }
    var isOverflow by remember { mutableStateOf(false) }
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(top = dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {
            Text(
                logData.description ?: "",
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                ),
                onTextLayout = { textLayoutResult ->
                    if (textLayoutResult.hasVisualOverflow) {
                        isOverflow = true
                    }
                }
            )
            if (isOverflow || isExpanded) {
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
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (logData.user != null) {
                    IconAndTextRow(
                        modifier = Modifier,
                        text = logData.user.name ?: "",
                        icon = painterResource(id = R.drawable.ic_name)
                    )
                }
                IconAndTextRow(
                    modifier = Modifier,
                    text = if (logData.createdAt != null) formatDateString(
                        logData.createdAt,
                        outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "N/A",
                    icon = painterResource(id = R.drawable.ic_clock)
                )
            }
        }
    }
}