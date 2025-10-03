package com.example.weatec.core.presentation

import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.ui.theme.LocalColors
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    inputFormat: String = "dd-MM-yyyy",
    displayFormat: String = "dd/MM/yyyy HH:mm",
    timeZone: TimeZone = TimeZone.getDefault(),
    label: String? = null,
    isEnabled: (Boolean) = true
) {

    val format = SimpleDateFormat(inputFormat, Locale.getDefault()).apply {
        this.timeZone = timeZone
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = if (value.isEmpty()) null else format.parse(value).time
    )
    val openDialog = remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .then(
                Modifier.clickable(
                    indication = null,
                    interactionSource = interactionSource,
                    onClick = {
                        openDialog.value = isEnabled
                    })
            )
    ) {

        val iconModifier = if (isEnabled) Modifier
            .size(30.dp)
            .padding(end = 10.dp)
            .clickable(onClick = {
                openDialog.value = true
            }) else
            Modifier
                .size(30.dp)
                .padding(end = 10.dp)

        AppTextField(
            value = if (value.isEmpty()) placeholder.ifEmpty { "--/--/---- --:--" } else formatDateString(
                value,
                inputFormat,
                displayFormat
            ),
            onValueChange = {},
            placeholder = placeholder,
            label = label,
            height = 40.dp,
            borderColor = LocalColors.current.textFieldHint,
            textStyle = TextStyle(
                fontSize = 12.sp,
                color = if (isEnabled) LocalColors.current.textFieldHint else LocalColors.current.textFieldHint.copy(
                    alpha = 0.5f
                )
            ),
            placeholderTextStyle = TextStyle(
                fontSize = 12.sp
            ),
            readOnly = true,
            isEnabled = isEnabled,
            trailingIcon = {
                Icon(
                    painterResource(R.drawable.ic_calender),
                    contentDescription = null,
                    tint = if (isEnabled) LocalColors.current.textFieldHint else LocalColors.current.textFieldHint.copy(
                        alpha = 0.5f
                    ),//MaterialTheme.colorScheme.surfaceVariant,
                    modifier = iconModifier,
                )
            }
        )
    }

    if (openDialog.value) {
        DatePickerDialog(
            onDismissRequest = {
                openDialog.value = false
            },
            confirmButton = {
                TextButton(onClick = {
                    val selectedDate = datePickerState.selectedDateMillis?.let {
                        format.format(Date(it))
                    } ?: ""
                    onValueChange(selectedDate)
                    openDialog.value = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    openDialog.value = false
                }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

}