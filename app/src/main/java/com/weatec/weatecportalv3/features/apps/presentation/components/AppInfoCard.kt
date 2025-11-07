package com.weatec.weatecportalv3.features.apps.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppDeviceCategory
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors


@Composable
fun AppInfoCard(app: App, showUserName: Boolean = false, commonDataViewModel: CommonDataViewModel, showDeleteButton: Boolean = false,onDelete: (() -> Unit)? = null, onClick: (() -> Unit)?) {

    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp,
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            if (showDeleteButton){
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End) {
                    IconButton(
                        onClick = {
                            onDelete?.invoke()
                        },
                        modifier = Modifier.size(24.dp),
                        content = {
                            Image(
                                painterResource(R.drawable.ic_trash),
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.Companion.drawBorder(
                    SideBorder.BOTTOM,
                    LocalColors.current.horizontalDivider
                ),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = app.appName ?: "N/A",
                    icon = null,
                    textStyle = TextStyle(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 2
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = "${app.id}",
                    icon = painterResource(id = R.drawable.comment_id),
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.app_platform),
                    text = app.appPlatform ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.app_package_name),
                    text = app.appPackageName ?: "N/A",
                )
            }

            if (showUserName) {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.user_name),
                    text = app.userName ?: "N/A",
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            CategoryInfo(
                category = app.categorization?.otherDevice,
                title = "Other Device",
                commonDataViewModel = commonDataViewModel
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            CategoryInfo(
                category = app.categorization?.phone,
                title = "Phone",
                commonDataViewModel = commonDataViewModel
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))
        }
    }
}

@Composable
private fun CategoryInfo(category: AppDeviceCategory?, title: String, commonDataViewModel: CommonDataViewModel) {

    val dataState by commonDataViewModel.dataState.collectAsState()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold
            )
        )
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.primary,
        thickness = 0.5.dp
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
    ) {
        HeadingWithText(
            modifier = Modifier.weight(1f),
            headingText = stringResource(R.string.type),
            text = dataState.appTypesList.firstOrNull { it.appTypeId == category?.appTypeNr }?.name
                ?: "-", //category?.appTypeName ?: "-",
            headingTextStyle = TextStyle(
                textAlign = TextAlign.Center
            ),
            textStyle = TextStyle(
                textAlign = TextAlign.Center
            )
        )
        HeadingWithText(
            modifier = Modifier.weight(1f),
            headingText = stringResource(R.string.category),
            text = dataState.guidelinesCategoriesList.values.flatten()
                .firstOrNull { it.id == category?.categoryId }?.name ?: "-",
            headingTextStyle = TextStyle(
                textAlign = TextAlign.Center
            ),
            textStyle = TextStyle(
                textAlign = TextAlign.Center
            )
        )
        HeadingWithText(
            modifier = Modifier.weight(1f),
            headingText = stringResource(R.string.score_level),
            text = dataState.categoryLevelsList.firstOrNull { it.categoryLevelCD == category?.categoryLevel }?.categoryLevelCD
                ?: "-",//category?.categoryLevel ?: "-",
            headingTextStyle = TextStyle(
                textAlign = TextAlign.Center
            ),
            textStyle = TextStyle(
                textAlign = TextAlign.Center
            )
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    WeatecTheme {
//        AppInfoCard(App()) {}
//    }
//}