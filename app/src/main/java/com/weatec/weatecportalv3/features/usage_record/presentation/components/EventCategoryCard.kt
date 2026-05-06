package com.weatec.weatecportalv3.features.usage_record.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.weatec.weatecportalv3.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.features.usage_record.data.EventCategory

@Composable
fun EventCategoryCard(modifier: Modifier = Modifier, item: EventCategory) {
    Box(
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FlowRow(maxLines = 2) {
                item.categoryId?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.id),
                        text = it.toString(),
                    )
                }
                item.categoryType?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.evaluator),
                        text = it,
                    )
                }

                item.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Category Name",
                        text = it,
                    )
                }

                item.topLevelName?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.top_level_category),
                        text = it,
                    )
                }

                item.level?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.category_level),
                        text = it,
                    )
                }

                item.categoryWeight?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.score),
                        text = it.toString(),
                    )
                }

                item.originalWeight?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.original_weight),
                        text = it,
                    )
                }

            }

        }
    }
}