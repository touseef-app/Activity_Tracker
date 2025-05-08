package com.example.weatec.core.presentation

import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DatePicker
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
import com.example.weatec.R
import com.example.weatec.ui.theme.LocalColors
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    format: String = "dd-MM-yyyy",
    modifier: Modifier = Modifier,
    label: String? = null,
) {

    val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getDefault()
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = format.parse(value).time
    )
    val openDialog = remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    // Displayed formatted date
//    val context = LocalContext.current
//    val selectedDate = datePickerState.selectedDateMillis?.let {
//        SimpleDateFormat("dd MMM yyyy", Locale.current).format(Date(it))
//    } ?: ""

    Box(
        modifier = modifier
            .then(
                Modifier.clickable(
                    indication = null,
                    interactionSource = interactionSource,
                    onClick = {
                        openDialog.value = true
                    })
            )
    ) {
        AppTextField(
            value = value,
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
                IconButton(onClick = {
                    openDialog.value = true
                }) {
                    Icon(
                        painterResource(R.drawable.ic_calender),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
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