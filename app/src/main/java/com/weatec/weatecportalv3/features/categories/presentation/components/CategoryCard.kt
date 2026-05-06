package com.weatec.weatecportalv3.features.categories.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
 fun CategoryCard(category: Category, onClick: () -> Unit, onDeleteClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 2.dp,
                    bottom = dimensionResource(R.dimen.padding_between_form_components)
                )
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {

//            IconAndTextRow(
//                text = device.name ?:"", icon = null, rightView = rightView,
//                border = SideBorder.BOTTOM
//            )

            Row(verticalAlignment = Alignment.Top) {
                Text(
                    /*"${category.topLevelName + ": "} */category.name ?: "",
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
                        .weight(1f)
                )

                Image(
                    modifier = Modifier.clickable(onClick = { onDeleteClick() })
                        .padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
                        .size(15.dp),
                    painter = painterResource(R.drawable.ic_trash),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                )
            }

            category.description?.let {
                Text(
                    category.description, style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
                )
            }

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth(),
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                category.topLevelName?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.level),
                        text = it,
                    )
                }
                category.sourceCategoryId?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.source_id),
                        text = "${category.sourceCategoryId}",
                    )
                }
                category.categoryType?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.type),
                        text = category.categoryType,
                    )
                }
                category.level?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.level),
                        text = category.level,
                    )
                }
                category.createdAt?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Date",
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
        CategoryCard(Category(), onClick = {}, onDeleteClick = {})
    }
}