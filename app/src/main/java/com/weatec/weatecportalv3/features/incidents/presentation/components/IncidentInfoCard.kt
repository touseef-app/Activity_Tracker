package com.weatec.weatecportalv3.features.incidents.presentation.components

import androidx.activity.ComponentActivity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.FlagColor
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun IncidentInfoCard(
    incident: Incident,
    @DrawableRes deviceIcon: Int = R.drawable.tab_devices,
    hideCongregation: Boolean = false,
    cardColors: CardColors = CardDefaults.elevatedCardColors(),
    commonDataViewModel: CommonDataViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
    onClick: ((Int) -> Unit)? = null
) {
    CustomElevatedCard(
        colors = cardColors,
        onClick = { onClick?.invoke(incident.incidentId ?: 0) }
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
                    modifier = Modifier,
                    text = incident.score ?: "",
                    icon = painterResource(R.drawable.ic_flag),
                    tint = FlagColor.Companion.fromString(incident.refLevelDisplayCd)?.color
                        ?: Color.Red,
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                    border = SideBorder.BOTTOM
                )
            }

            Text(
                incident.name ?: "", style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components))
            )

            if (incident.description?.isNotEmpty() == true) {
                var isOverflow by remember { mutableStateOf(false) }
                var isExpanded by remember { mutableStateOf(false) }
                Column(
                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        incident.description ?: "",
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp
                        ),
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { textLayoutResult ->
                            if (textLayoutResult.hasVisualOverflow) {
                                isOverflow = true
                            }
                        }
                    )
                    if (isOverflow || isExpanded) {
                        Text(
                            text = if (isExpanded) stringResource(R.string.show_less) else stringResource(
                                R.string.read_more
                            ),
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
                }
            }

            LazyVerticalGrid(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .drawBorder(
                        SideBorder.BOTTOM,
                        LocalColors.current.horizontalDivider
                    ),
                columns = GridCells.Fixed(2),
                userScrollEnabled = false,
            ) {
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth(),
//            ) {
                item {
                    IconAndTextRow(
                        modifier = Modifier,//.weight(1f),
                        incident.deviceName ?: "",
                        painterResource(getDeviceIcon(incident, commonDataViewModel.devicesList.value)),
                    )
                }
                if (!hideCongregation) {
                    item {
                        IconAndTextRow(
                            modifier = Modifier,//.weight(1f),
                            text = incident.wwmrcDivision ?: "",
                            icon = painterResource(R.drawable.ic_congregation),
                        )
                    }
                }
//            }
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth(),
//            ) {
                item {
                    IconAndTextRow(
                        modifier = Modifier.fillMaxWidth(),//.weight(1f),
                        incident.statusDescription ?: "",
                        painterResource(R.drawable.ic_info),
//                        border = SideBorder.BOTTOM
                    )
                }
//                item {
//                    IconAndTextRow(
//                        modifier = Modifier,//.weight(1f),
//                        text = "   ",
//                        icon = painterResource(R.drawable.tab_dummy),
//                        border = SideBorder.BOTTOM
//                    )
//                }
//            }
            }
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
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = if (incident.eventDate != null) formatDateString(
                        incident.eventDate, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                    icon = painterResource(R.drawable.ic_clock),
                )
            }

        }
    }
}

@DrawableRes
fun getDeviceIcon(incident: Incident, deviceTypes: List<DeviceType>): Int {
    val type = deviceTypes.firstOrNull { it.typeId == incident.deviceCategoryTypeNr }
    return if (type?.name?.contains("Phone", true) == true) {
        R.drawable.ic_mobile
    } else if (type?.name?.contains("Unknown", true) == true) {
        R.drawable.ic_question
    } else {
        R.drawable.other_devices
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    WeatecTheme {
//        Column {
//            IncidentInfoCard(Incident(), onClick = {})
//            IncidentInfoCard(Incident(), hideCongregation = true, onClick = {})
//        }
//    }
//}