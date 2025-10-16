package com.weatec.weatecportalv3.features.usage_record.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.weatec.weatecportalv3.R
import androidx.compose.ui.res.dimensionResource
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

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category",
                    text = item.topLevelName ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category Level",
                    text = item.level ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Category Weight",
                    text = "${item.categoryWeight}",
                )
            }

        }
    }
}