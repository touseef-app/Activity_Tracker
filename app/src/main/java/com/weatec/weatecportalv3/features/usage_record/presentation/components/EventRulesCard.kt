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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.system_rules.data.Rule

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventRulesCard(
    modifier: Modifier = Modifier,
    info: Rule,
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
                info.valueTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.url_keyword),
                        text = it,
                    )
                }
                info.creatDt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.created_date),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                    )
                }

                info.refRuleTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.rule_type),
                        text = it,
                    )
                }
                info.pointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.each_rule_points),
                        text = it,
                    )
                }

                info.maxScoreNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.max_points),
                        text = it,
                    )
                }
                info.totalPoints?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.total_points),
                        text = it,
                    )
                }

                info.timesSeen?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.times_seen),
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

                info.startTimeDt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.start_time),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                    )
                }
                info.endTimeDt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.end_time),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                    )
                }
            }
        }
    }
}