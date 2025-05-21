package com.example.weatec.core.utils

import android.R.attr.value
import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.text.ParseException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun getStatusBarHeight(): Dp {
    return WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
}

fun getDateDaysAgo(days: Int = 7): Date {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -days)
    return calendar.time
}

fun getDateDaysAgo(days: Int = 7, format: String): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -days)
    val formatter = SimpleDateFormat(format, Locale.getDefault())
    return formatter.format(calendar.time)
}

fun getCurrentDate(): Date {
    return Date()
}

fun getCurrentDate(format: String): String {
    val formatter = SimpleDateFormat(format, Locale.getDefault())
    return formatter.format(Date())
}

fun formatDate(
    input: Date,
    outputFormat: String = "dd/MM/yyyy hh:mm"
): String {
    return try {
        val to = SimpleDateFormat(outputFormat, Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }
        to.format(input)
    } catch (e: ParseException) {
        "" // Return empty string or fallback value on error
    } catch (e: Exception) {
        "" // Handles unexpected errors like null input, etc.
    }
}

fun formatDateString(
    input: String,
    inputFormat: String = "yyyy-MM-dd HH:mm:ss",
    outputFormat: String = "dd/MM/yyyy hh:mm"
): String {
    return try {
        val from = SimpleDateFormat(inputFormat, Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }
        val date = from.parse(input)
        val to = SimpleDateFormat(outputFormat, Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }
        to.format(date)
    } catch (e: ParseException) {
        "" // Return empty string or fallback value on error
    } catch (e: Exception) {
        "" // Handles unexpected errors like null input, etc.
    }
}

fun Modifier.drawBorder(border: SideBorder, lineColor : Color): Modifier = this
    .drawBehind {
        val strokeWidth = 1.dp.toPx()
        val start = if (border == SideBorder.BOTTOM) Offset(0f, size.height) else Offset(
            0f,
            0f
        )
        val end =
            if (border == SideBorder.BOTTOM) Offset(size.width, size.height) else Offset(
                size.width,
                0f
            )
        drawLine(
            color = lineColor,
            start = start,
            end = end,
            strokeWidth = strokeWidth
        )
    }