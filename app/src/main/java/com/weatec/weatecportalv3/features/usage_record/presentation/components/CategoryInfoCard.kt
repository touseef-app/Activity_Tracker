package com.weatec.weatecportalv3.features.usage_record.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.features.usage_record.data.EventCategory
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryInfoCard(
    modifier: Modifier = Modifier,
    info: EventCategory,
    colors: CardColors = CardDefaults.elevatedCardColors(),
    elevation: CardElevation = CardDefaults.elevatedCardElevation(),
    addShadow: Boolean = true,
) {
    CustomElevatedCard(
        modifier = modifier,
        colors = colors,
        elevation = elevation,
        addShadow = addShadow,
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
                info.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.name),
                        text = it,
                    )
                }
                info.level?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.level),
                        text = it,
                    )
                }

                info.originalWeight?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.original_weight),
                        text = it,
                    )
                }
                info.createdAt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.created_date),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        CategoryInfoCard(Modifier, info = EventCategory(name = "Cat. name"))
    }
}