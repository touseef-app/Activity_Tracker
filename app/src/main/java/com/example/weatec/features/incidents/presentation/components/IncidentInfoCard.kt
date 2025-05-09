package com.example.weatec.features.incidents.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import com.example.weatec.R

@Composable
 fun IncidentInfoCard(incident: Incident, onClick: () -> Unit) {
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
                   text = incident.id,
                   icon = painterResource(R.drawable.comment_id),
                    hideDivider = false
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = incident.score,
                    icon = painterResource(R.drawable.ic_flag),
                    tint = MaterialTheme.colorScheme.onSurface,
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                    hideDivider = false
                )
            }

            Text(
                incident.name, style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            Text(
                incident.description, style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.deviceName,
                    painterResource(R.drawable.tab_devices),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.congregation,
                    icon = painterResource(R.drawable.ic_congregation),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    incident.status,
                    painterResource(R.drawable.ic_info),
                    hideDivider = false
                )

                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = "",
                    icon = null,
                    hideDivider = false
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.userName,
                    icon = painterResource(R.drawable.ic_user_profile),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = incident.createdAt,
                    icon = painterResource(R.drawable.ic_clock),
                )
            }

        }
    }
}