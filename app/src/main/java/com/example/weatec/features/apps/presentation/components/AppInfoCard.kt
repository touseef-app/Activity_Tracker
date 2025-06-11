package com.example.weatec.features.apps.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.features.apps.data.AppInfo
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme


@Composable
fun AppInfoCard(app: AppInfo, onClick: () -> Unit) {

    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp,
                    horizontal =  dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(
                modifier = Modifier.drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider),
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

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    "Other Device",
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
                    text = "Private",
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
                    text = "Window Desktop Application",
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
                    text = "Green",
                    headingTextStyle = TextStyle(
                        textAlign = TextAlign.Center
                    ),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center
                    )
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    "Phone",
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
                    text = "Private",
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
                    text = "Window Desktop Application",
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
                    text = "Green",
                    headingTextStyle = TextStyle(
                        textAlign = TextAlign.Center
                    ),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center
                    )
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        AppInfoCard(AppInfo()) {}
    }
}