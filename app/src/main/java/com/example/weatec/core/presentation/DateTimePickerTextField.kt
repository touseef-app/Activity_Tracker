package com.example.weatec.core.presentation

import android.R.id.input
import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import android.util.Log
import android.util.Log.v
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.weatec.R
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.ui.theme.LocalColors
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    inputFormat: String = "dd-MM-yyyy HH:mm",
    displayFormat: String = "dd/MM/yyyy HH:mm",
    timeZone: TimeZone = TimeZone.getDefault(),
    label: String? = null,
    isEnabled: (Boolean) = true
) {

    val dateF = inputFormat.split(" ").first()
    val format = SimpleDateFormat(dateF, Locale.getDefault()).apply {
        this.timeZone = timeZone
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = if (value.isEmpty()) null else format.parse(value.split(" ").first()).time
    )
    val showDateDialog = remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val formatT = SimpleDateFormat(inputFormat, Locale.getDefault()).apply {
        this.timeZone = timeZone
    }

    val calendar = Calendar.getInstance(java.util.TimeZone.getTimeZone(timeZone.id))
    val date: Date? = try {
        formatT.parse(value)
    } catch (e: Exception) {
        e.printStackTrace()
        calendar.time
    }
    calendar.time = date!!
    val showTimeDialog = remember { mutableStateOf(false) }
    val timeState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE),
        is24Hour = true
    )

    Box(
        modifier = modifier
            .then(
                Modifier.clickable(
                    indication = null,
                    interactionSource = interactionSource,
                    onClick = {
                        showDateDialog.value = isEnabled
                    })
            )
    ) {

        val iconModifier = if (isEnabled) Modifier
            .size(30.dp)
            .padding(end = 10.dp)
            .clickable(onClick = {
                showDateDialog.value = true
            }) else
            Modifier
                .size(30.dp)
                .padding(end = 10.dp)

        val parsed = formatDateString(
            value,
            inputFormat,
            displayFormat
        )
        AppTextField(
            value = if (value.isEmpty() || parsed.isEmpty()) "--/--/---- --:--" else parsed,
            onValueChange = {},
            placeholder = placeholder,
            label = label,
            height = 40.dp,
            borderColor = LocalColors.current.textFieldHint,
            textStyle = TextStyle(
                fontSize = 12.sp,
                color = LocalColors.current.textFieldHint
            ),
            placeholderTextStyle = TextStyle(
                fontSize = 12.sp
            ),
            readOnly = true,
            isEnabled = false,
            trailingIcon = {
                Icon(
                    painterResource(R.drawable.ic_calender),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = iconModifier,
                )
            }
        )
    }

    if (showDateDialog.value) {
        DatePickerDialog(
            onDismissRequest = {
                showDateDialog.value = false
            },
            confirmButton = {
                TextButton(onClick = {
                    showDateDialog.value = false
                    showTimeDialog.value = true
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDateDialog.value = false
                }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimeDialog.value) {
        Dialog(
            onDismissRequest = { showTimeDialog.value = false },
            properties = DialogProperties(usePlatformDefaultWidth = true)
        ) {
            ElevatedCard(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.extraLarge
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        text = "Select time"
                    )
                    TimePicker(
                        state = timeState,
                        layoutType = TimePickerLayoutType.Vertical,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            modifier = Modifier.padding(end = 8.dp),
                            onClick = { showTimeDialog.value = false }
                        ) {
                            Text(
                                text = "Cancel"
                            )
                        }
                        Button(
                            modifier = Modifier.padding(start = 8.dp),
                            onClick = {
                                val selectedDate = datePickerState.selectedDateMillis?.let {
                                    format.format(Date(it))
                                } ?: ""
                                var dateTime =
                                    selectedDate//" ${timeState.hour}:${timeState.minute}"
                                val timeFormat = inputFormat.split(" ").last()
                                if (timeFormat == "HH:mm") {
                                    dateTime += " %02d:%02d".format(
                                        timeState.hour,
                                        timeState.minute
                                    )
                                } else if (timeFormat == "HH:mm:ss") {
                                    dateTime += " %02d:%02d:00".format(
                                        timeState.hour,
                                        timeState.minute,
                                    )
                                }
                                Log.d("jun", dateTime)
                                onValueChange(dateTime)
                                showTimeDialog.value = false
                            }
                        ) {
                            Text(text = "OK")
                        }
                    }
                }
            }
        }
    }

}