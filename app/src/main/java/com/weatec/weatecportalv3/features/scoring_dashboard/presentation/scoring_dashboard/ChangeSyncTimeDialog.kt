package com.weatec.weatecportalv3.features.scoring_dashboard.presentation.scoring_dashboard

import android.annotation.SuppressLint
import android.icu.util.TimeZone
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.DateTimePickerTextField
import com.weatec.weatecportalv3.core.utils.getCurrentDate
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import java.util.Calendar
import kotlin.math.abs

@Composable
fun ChangeSyncTimeDialog(
    onBackClick: () -> Unit = {},
    onSave: (String) -> Unit = {}
) {

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val dateTime = remember { mutableStateOf(getCurrentDate("yyyy-MM-dd HH:mm:ss")) }


    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val context = LocalContext.current

        CustomElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    top = paddingTop,
                    bottom = paddingBottom.times(2.0f) + paddingTop
                ), shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        stringResource(R.string.change_sync_time),
                        modifier = Modifier,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    IconButton(
                        onBackClick,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                DateTimePickerTextField(
                    modifier = Modifier,
                    value = dateTime.value,
                    onValueChange = { dateTime.value = it },
                    label = "New Datastream Sync Time",
                    inputFormat = "yyyy-MM-dd HH:mm:ss",
                    displayFormat = "dd/MM/yyyy HH:mm",
                    timeZone = TimeZone.getTimeZone("UTC")
                )

                Text(
                    "*The selected sync time will be converted as ${getTimeZoneString()} and will be applicable with the next call.",
                    modifier = Modifier,
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                AppFilledButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.save)
                ) {
                    onSave(dateTime.value)
                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
private fun getTimeZoneString(): String {
    val tz = TimeZone.getDefault()
    val offsetMillis = tz.getOffset(Calendar.getInstance().timeInMillis)
    val totalMinutes = offsetMillis / (1000 * 60)
    val hours = totalMinutes / 60
    val minutes = abs(totalMinutes % 60)
    val sign = if (hours >= 0) "+" else "-"

    return if (minutes == 0) {
        String.format("UTC%s%dHr", sign, abs(hours))
    } else {
        String.format("UTC%s%d:%02dHr", sign, abs(hours), minutes)
    }
}