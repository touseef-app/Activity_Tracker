package com.example.weatec.core.utils

import android.R.attr.value
import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import java.text.ParseException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

@Composable
fun getStatusBarHeight(): Dp {
    return WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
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