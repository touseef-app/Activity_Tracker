package com.example.weatec.features.reports.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import com.example.weatec.R
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.utils.FlagColor
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.ui.theme.WeatecTheme

@Composable
 fun IncidentCard(incident: Incident, onClick: () -> Unit) {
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
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                   text = incident.incidentId.toString(),
                   icon = painterResource(R.drawable.comment_id),
                    border = SideBorder.BOTTOM
                )

                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.status ?: "",
                    icon = painterResource(R.drawable.comment_id),
                    border = SideBorder.BOTTOM
                )
//                IconAndTextRow(
//                    modifier = Modifier,
//                    text = incident.score ?: "",
//                    icon = painterResource(R.drawable.ic_flag),
//                    tint = FlagColor.fromString(incident.refLevelDisplayCd)?.color ?: Color.Red,
//                    textStyle = TextStyle(
//                        color = LocalColors.current.textFieldHint
//                    ),
//                    border = SideBorder.BOTTOM
//                )
            }

            Text(
                incident.name ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            Text(
                incident.description ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )
            Row(
                Modifier
                    .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider)
                    .padding(bottom = 10.dp)
            ){
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Score Change",
                    text = incident.scoreChangeTotal ?: "N/A",
                )

                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Current Score",
                    text = incident.score ?: "N/A",
                )
            }

            /*Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.deviceName ?: "",
                    painterResource(R.drawable.tab_devices),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.wwmrcDivision ?: "",
                    icon = painterResource(R.drawable.ic_congregation),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.statusDescription ?: "",
                    painterResource(R.drawable.ic_info),
                    border = SideBorder.BOTTOM
                )

                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "   ",
                    icon = painterResource(R.drawable.tab_dummy),
                    border = SideBorder.BOTTOM
                )
            }*/

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.userName ?: "",
                    icon = painterResource(R.drawable.ic_name),
//                    border = SideBorder.TOP
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.createdAt ?: "",
                    icon = painterResource(R.drawable.ic_clock),
//                    border = SideBorder.TOP
                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        IncidentCard(Incident(), onClick = {})
    }
}