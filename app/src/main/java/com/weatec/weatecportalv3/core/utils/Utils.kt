package com.weatec.weatecportalv3.core.utils

import android.Manifest
import android.app.Activity
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.features.reports.data.api.UserWithDevices
import com.google.gson.annotations.SerializedName
import com.itextpdf.text.BaseColor
import com.itextpdf.text.Document
import com.itextpdf.text.Element
import com.itextpdf.text.Font
import com.itextpdf.text.FontFactory
import com.itextpdf.text.PageSize
import com.itextpdf.text.Paragraph
import com.itextpdf.text.Phrase
import com.itextpdf.text.pdf.PdfPCell
import com.itextpdf.text.pdf.PdfPTable
import com.itextpdf.text.pdf.PdfWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.text.DateFormatSymbols
import java.text.ParseException
import java.time.Month
import java.time.Year
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.collections.orEmpty
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties

@Composable
fun getStatusBarHeight(): Dp {
    return WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
}

fun getEventDateRange(
    eventDateStr: String,
    inputFormat: String = "yyyy-MM-dd HH:mm:ss"
): Pair<String, String>? {

    return try {
        val formatter = SimpleDateFormat(inputFormat, Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }

        val eventDate = formatter.parse(eventDateStr) ?: return null

        val calendar = Calendar.getInstance()

        // start date = -1 month
        calendar.time = eventDate
        calendar.add(Calendar.MONTH, -1)
        val startDate = calendar.time

        // end date = +1 month
        calendar.time = eventDate
        calendar.add(Calendar.MONTH, 1)
        val endDate = calendar.time

        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        Pair(
            outputFormat.format(startDate),
            outputFormat.format(endDate)
        )

    } catch (e: Exception) {
        null
    }
}

fun formatGraphLabels(value: Float, maxValue: Float): String {
    return when {
        maxValue >= 1_000_000f -> {
            val v = value / 1_000_000f
            if (v % 1f == 0f) "${v.toInt()}M"
            else "${"%.1f".format(v)}M"
        }
        maxValue >= 100_000f -> {
            val v = value / 1_000f
            if (v % 1f == 0f) "${v.toInt()}k"
            else "${"%.1f".format(v)}k"
        }
        else -> {
            value.toInt().toString()
        }
    }
}

fun getDatesBetween(startDateStr: String, endDateStr: String): List<String> {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val startDate = formatter.parse(startDateStr)!!
    val endDate = formatter.parse(endDateStr)!!

    val dates = mutableListOf<String>()
    val calendar = Calendar.getInstance()
    calendar.time = startDate

    while (!calendar.time.after(endDate)) {
        dates.add(formatter.format(calendar.time))
        calendar.add(Calendar.DATE, 1)
    }

    return dates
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
        input // Return empty string or fallback value on error
    } catch (e: Exception) {
        input // Handles unexpected errors like null input, etc.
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

fun getMonthsMap(): List<Pair<String, Int>> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        // API 26+: use java.time.Month
        Month.entries.map { month ->
            val name = month.getDisplayName(TextStyle.FULL, Locale.getDefault())
            val number = month.value // 1 = January
            name to number
        }
    } else {
        // Below API 26: use java.text.DateFormatSymbols
        DateFormatSymbols(Locale.getDefault()).months
            .take(12) // Exclude empty month at index 12 (some locales may include 13th empty element)
            .mapIndexed { index, name ->
                name to (index + 1) // 1 = January
            }
    }
}

fun getCurrentYear() : Int{
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Year.now().value
    } else {
        Calendar.getInstance().get(Calendar.YEAR)
    }
}

val usageTypesList: List<DropdownItem> = listOf(
    DropdownItem(label = "app_activity", value = "app_activity"),
    DropdownItem(label = "score_change", value = "score_change"),
    DropdownItem(label = "site_checked", value = "site_checked"),
    DropdownItem(label = "system_event", value = "system_event"),
    DropdownItem(label = "search_result_url", value = "search_result_url"),
    DropdownItem(label = "visited_url", value = "visited_url"),
    DropdownItem(label = "device_state", value = "device_state"),
    DropdownItem(label = "app_report", value = "app_report"),
    DropdownItem(label = "screenshot_only", value = "screenshot_only"),
)

fun String.toSnakeCase(): String {
    return this.replace(Regex("([a-z])([A-Z])"), "$1_$2")
        .lowercase()
}

/*fun generateRandomPassword(length: Int = 12): String {
    val allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#\$%^&*()-_=+"
    return (1..length)
        .map { allowedChars.random() }
        .joinToString("")
}*/

fun generateRandomPassword(length: Int = 10): String {
    require(length >= 8) { "Password length must be at least 8" }

    val uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val lowercase = "abcdefghijklmnopqrstuvwxyz"
    val digits = "0123456789"
    val special = "!@#\$%^&*()-_=+"

    val allChars = uppercase + lowercase + digits + special

    val passwordChars = mutableListOf<Char>().apply {
        add(uppercase.random())
        add(lowercase.random())
        add(digits.random())
        add(special.random())

        // fill remaining length
        repeat(length - 4) {
            add(allChars.random())
        }
    }

    // shuffle so pattern is not predictable
    return passwordChars.shuffled().joinToString("")
}

fun checkAndRequestStoragePermission(activity: Activity): Boolean {
    return if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
        ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        != PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            1001
        )
        false
    } else {
        true
    }
}

fun openExcel(uri: Uri, context: Context){
    val openIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.ms-excel")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(openIntent)
    } catch (e: ActivityNotFoundException) {
        AppToast.makeText(context, "No Excel viewer app installed", Toast.LENGTH_LONG).show()
    }
}

suspend fun exportPdfFromCsvStream(
    context: Context,
    csvInputStream: InputStream,
    outputUri: Uri,
    title: String = "Exported Data",
    dateRange: String,
    tableHeaders: List<String>,
) {
    val document = Document()

    context.contentResolver.openOutputStream(outputUri)?.use { os ->
        PdfWriter.getInstance(document, os)
        document.open()

        val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)

        // Add title
        val titleParagraph = Paragraph(title, titleFont)
        titleParagraph.alignment = Element.ALIGN_CENTER
        document.add(titleParagraph)

        document.add(Paragraph(dateRange))
        document.add(Paragraph("\n"))

        // Table with FIXED column count
        val table = PdfPTable(tableHeaders.size)
        table.widthPercentage = 100f
        table.headerRows = 1   // ← repeat header on each page

        val headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f)
        val rowFont = FontFactory.getFont(FontFactory.HELVETICA, 10f)

        // Add table headers once
        tableHeaders.forEach { h ->
            val cell = PdfPCell(Paragraph(h, headerFont))
            cell.horizontalAlignment = Element.ALIGN_CENTER
            table.addCell(cell)
        }

        // Read CSV line by line — NO memory growth
        BufferedReader(InputStreamReader(csvInputStream)).use { reader ->
            var line: String?
            reader.readLine() // skip first header row from CSV

            while (reader.readLine().also { line = it } != null) {
                val row = parseCsvRow(line!!)

                // Add cells
                for (i in tableHeaders.indices) {
                    val value = if (i < row.size) row[i] else ""
                    table.addCell(PdfPCell(Paragraph(value, rowFont)))
                }

                // Important:
                // If table gets too big, flush it to PDF and clear rows
                if (table.rows.size > 200) {   // batches of 200 rows
                    document.add(table)
                    table.deleteBodyRows() // delete only body rows
                }
            }
        }

        // Add remaining rows
        if (table.rows.isNotEmpty()) {
            document.add(table)
        }

        document.close()
    }
}

suspend fun createPdfFromCsvStream(
    context: Context,
    csvInputStream: InputStream,
    title: String = "Exported Data",
    dateRange: String,
    tableHeaders: List<String>,
    fileName: String = "exported_data.pdf"
): File? {

    return withContext(Dispatchers.IO) {
        try {
            val pdfFile = File(context.cacheDir, fileName)
            val document = Document()

            pdfFile.outputStream().use { os ->
                PdfWriter.getInstance(document, os)
                document.open()

                val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)

                // Title
                document.add(
                    Paragraph(title, titleFont).apply {
                        alignment = Element.ALIGN_CENTER
                    }
                )

                document.add(Paragraph(dateRange))
                document.add(Paragraph("\n"))

                // Table with fixed column count
                val table = PdfPTable(tableHeaders.size).apply {
                    widthPercentage = 100f
                    headerRows = 1
                }

                val headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f)
                val rowFont = FontFactory.getFont(FontFactory.HELVETICA, 10f)

                // Headers (added once, repeated automatically)
                tableHeaders.forEach { header ->
                    PdfPCell(Paragraph(header, headerFont)).apply {
                        horizontalAlignment = Element.ALIGN_CENTER
                        table.addCell(this)
                    }
                }

                // Stream CSV (no memory growth)
                BufferedReader(InputStreamReader(csvInputStream)).use { reader ->
                    reader.readLine() // skip CSV header row

                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val row = parseCsvRow(line!!)

                        for (i in tableHeaders.indices) {
                            val value = row.getOrNull(i).orEmpty()
                            table.addCell(PdfPCell(Paragraph(value, rowFont)))
                        }

                        // Flush in batches
                        if (table.rows.size > 200) {
                            document.add(table)
                            table.deleteBodyRows()
                        }
                    }
                }

                // Add remaining rows
                if (table.rows.isNotEmpty()) {
                    document.add(table)
                }

                document.close()
            }

            pdfFile

        } catch (e: Exception) {
            AppToast.makeText(
                context,
                "Failed to generate PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            null
        }
    }
}


private fun parseCsvRow(line: String): List<String> {
    val result = mutableListOf<String>()
    var current = StringBuilder()
    var insideQuotes = false

    for (char in line) {
        when {
            char == '"' -> insideQuotes = !insideQuotes
            char == ',' && !insideQuotes -> {
                result.add(current.toString())
                current = StringBuilder()
            }
            else -> current.append(char)
        }
    }
    result.add(current.toString())

    return result.map { it.trim().trim('"') }
}

fun downloadFile(
    context: Context,
    fileUrl: String,
    fileName: String
): Long {
    val request = DownloadManager.Request(Uri.parse(fileUrl))
        .setTitle(fileName)
        .setDescription("Downloading file…")
        .setNotificationVisibility(
            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
        )
        .setAllowedOverMetered(true)
        .setAllowedOverRoaming(true)
        .setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            fileName
        )

    val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    return downloadManager.enqueue(request)
}

fun observeDownload(
    context: Context,
    downloadId: Long,
    onCompleted: (Uri) -> Unit,
    onFailed: () -> Unit,
) {
    val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    CoroutineScope(Dispatchers.IO).launch {
        var downloading = true

        while (downloading) {
            val query = DownloadManager.Query().setFilterById(downloadId)
            val cursor = downloadManager.query(query)

            if (cursor.moveToFirst()) {
                when (
                    cursor.getInt(
                        cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                    )
                ) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        downloading = false

                        val fileUri = downloadManager.getUriForDownloadedFile(downloadId)
                        withContext(Dispatchers.Main) { onCompleted(fileUri) }
                    }

                    DownloadManager.STATUS_FAILED -> {
                        downloading = false
                        withContext(Dispatchers.Main) { onFailed() }
                    }
                }
            }

            cursor.close()
            delay(500) // polling interval
        }
    }
}

suspend fun <T> exportExcelFileToUri(
    context: Context,
    uri: Uri,
    data: List<T>,
    headers: List<String>? = null,
    sheetName: String,
    includeHeaders: Boolean = true,
    rowMapper: (T) -> Map<String, Any?>
) {
    val workbook = HSSFWorkbook()
    val sheet = workbook.createSheet(sheetName)

    // Headers
    val startRowIndex = if (includeHeaders && headers != null) {
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            headerRow.createCell(index).setCellValue(title)
        }
        1
    } else {
        0
    }

    // Data rows
    data.forEachIndexed { rowIndex, item ->
        val row = sheet.createRow(startRowIndex + rowIndex)
        val rowData = rowMapper(item)

        val keys = headers ?: rowData.keys.toList()

        keys.forEachIndexed { colIndex, key ->
            val value = rowData[key]
            when (value) {
                is Number -> row.createCell(colIndex).setCellValue(value.toDouble())
                is Boolean -> row.createCell(colIndex).setCellValue(value)
                is String -> row.createCell(colIndex).setCellValue(value)
                else -> row.createCell(colIndex).setCellValue(value?.toString() ?: "")
            }
        }
    }

    // Write workbook into the selected Uri
    try {
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                workbook.write(out)
            } ?: throw Exception("Unable to open output stream for the selected file")
        }

        workbook.close()

        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Excel saved successfully!", Toast.LENGTH_LONG).show()
            openExcel(uri, context)
        }

    } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Error saving Excel: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

suspend fun exportUsersWithDevicesExcelToUri(
    context: Context,
    uri: Uri,
    data: List<UserWithDevices>,
) {
    val workbook = HSSFWorkbook()
    val sheet = workbook.createSheet("User List Report")

    var rowIndex = 0

    data.forEach { user ->
        val devices = user.devices.orEmpty()

        if (devices.isNotEmpty()) {
            // Write device header (once per user)
            val deviceHeaderRow = sheet.createRow(rowIndex++)
            val deviceHeaders = listOf("Device Name", "Platform", "Type", "Notes")
            deviceHeaders.forEachIndexed { index, title ->
                deviceHeaderRow.createCell(index).setCellValue(title)
            }

            // Write device rows
            devices.forEach { device ->
                val row = sheet.createRow(rowIndex++)
                row.createCell(0).setCellValue(device.deviceName ?: "")
                row.createCell(1).setCellValue(device.platform ?: "")
                row.createCell(2).setCellValue(device.source ?: "")
                row.createCell(3).setCellValue(device.notes ?: "")
            }
            val row = sheet.createRow(rowIndex++)
            row.createCell(0).setCellValue("Devices on this user = "+ devices.size)

        } else {
            // Write single user row if no devices
            val row = sheet.createRow(rowIndex++)
            row.createCell(0).setCellValue("User Name")
            row.createCell(1).setCellValue("Email")
            rowIndex++ // Space after header
            val dataRow = sheet.createRow(rowIndex++)
            dataRow.createCell(0).setCellValue(user.userName ?: "")
            dataRow.createCell(1).setCellValue(user.email ?: "")
        }

        rowIndex++ // Add space between users
    }

    // Write workbook into the selected Uri
    try {
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                workbook.write(out)
            } ?: throw Exception("Unable to open output stream for the selected file")
        }

        workbook.close()

        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Excel saved successfully!", Toast.LENGTH_LONG).show()
            openExcel(uri, context)
        }

    } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Error saving Excel: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

/*

suspend fun <T> exportExcelFile(
    context: Context,
    data: List<T>,
    headers: List<String>? = null, // Optional
    fileName: String,
    sheetName: String,
    includeHeaders: Boolean = true,
    rowMapper: (T) -> Map<String, Any?>
) {
    val workbook = HSSFWorkbook()
    val sheet = workbook.createSheet(sheetName)

    val startRowIndex = if (includeHeaders && headers != null) {
        // Write header row
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            headerRow.createCell(index).setCellValue(title)
        }
        1
    } else {
        0
    }

    // Write data rows
    data.forEachIndexed { rowIndex, item ->
        val row = sheet.createRow(startRowIndex + rowIndex)
        val rowData = rowMapper(item)
        val keys = headers ?: rowData.keys.toList() // fallback to map keys if no headers

        keys.forEachIndexed { colIndex, key ->
            val value = rowData[key]
            when (value) {
                is Number -> row.createCell(colIndex).setCellValue(value.toDouble())
                is Boolean -> row.createCell(colIndex).setCellValue(value)
                is String -> row.createCell(colIndex).setCellValue(value)
                else -> row.createCell(colIndex).setCellValue(value?.toString() ?: "")
            }
        }
    }

    // Save to file
    val dir = File(context.getExternalFilesDir(null), "excels")
    if (!dir.exists()) dir.mkdirs()
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())

    val file = File(dir, "${fileName}_$timestamp.xls")

    try {
        withContext(Dispatchers.IO) {
            FileOutputStream(file).use { workbook.write(it) }
        }
        workbook.close()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Excel saved at: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Error saving Excel: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

suspend fun exportUsersWithDevicesExcel(
    context: Context,
    data: List<UserWithDevices>,
    fileName: String = "user_device_report.xls"
) {
    val workbook = HSSFWorkbook()
    val sheet = workbook.createSheet("User List Report")

    var rowIndex = 0

    data.forEach { user ->
        val devices = user.devices.orEmpty()

        if (devices.isNotEmpty()) {
            // Write device header (once per user)
            val deviceHeaderRow = sheet.createRow(rowIndex++)
            val deviceHeaders = listOf("Device Name", "Platform", "Type", "Notes")
            deviceHeaders.forEachIndexed { index, title ->
                deviceHeaderRow.createCell(index).setCellValue(title)
            }

            // Write device rows
            devices.forEach { device ->
                val row = sheet.createRow(rowIndex++)
                row.createCell(0).setCellValue(device.deviceName ?: "")
                row.createCell(1).setCellValue(device.platform ?: "")
                row.createCell(2).setCellValue(device.source ?: "")
                row.createCell(3).setCellValue(device.notes ?: "")
            }
            val row = sheet.createRow(rowIndex++)
            row.createCell(0).setCellValue("Devices on this user = "+ devices.size)

        } else {
            // Write single user row if no devices
            val row = sheet.createRow(rowIndex++)
            row.createCell(0).setCellValue("User Name")
            row.createCell(1).setCellValue("Email")
            rowIndex++ // Space after header
            val dataRow = sheet.createRow(rowIndex++)
            dataRow.createCell(0).setCellValue(user.userName ?: "")
            dataRow.createCell(1).setCellValue(user.email ?: "")
        }

        rowIndex++ // Add space between users
    }

    // Save file
    val dir = File(context.getExternalFilesDir(null), "excels")
    if (!dir.exists()) dir.mkdirs()
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val file = File(dir, "${fileName}_$timestamp.xls")

    try {
        withContext(Dispatchers.IO) {
            FileOutputStream(file).use { workbook.write(it) }
        }
        workbook.close()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Excel saved at: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Error saving Excel: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
*/

fun openPdf(uri: Uri, context: Context){
    val openIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // required if using appContext
    }

    try {
        context.startActivity(openIntent)
    } catch (e: ActivityNotFoundException) {
        AppToast.makeText(context, "No PDF viewer app installed", Toast.LENGTH_LONG).show()
    }
}

suspend fun <T> exportPdfFileToUri(
    context: Context,
    uri: Uri,
    data: List<T>,
    title: String,
    dateRange: String,
    headers: List<String>? = null,
    includeHeaders: Boolean = true,
    rowMapper: (T) -> Map<String, Any?>
) {
    if (data.isEmpty()) {
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val outputStream = context.contentResolver.openOutputStream(uri)
        ?: throw Exception("Unable to open output stream")

    val document = Document(PageSize.A4.rotate(), 16f, 16f, 16f, 16f)

    try {
        withContext(Dispatchers.IO) {
            PdfWriter.getInstance(document, outputStream)
        }

        document.open()

        val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)
        val headerFont = Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.WHITE)
        val cellFont = Font(Font.FontFamily.HELVETICA, 11f)

        val titleParagraph = Paragraph(title, titleFont)
        titleParagraph.alignment = Element.ALIGN_CENTER
        document.add(titleParagraph)

        document.add(Paragraph(dateRange))
        document.add(Paragraph(" "))

        val firstRow = rowMapper(data.first())
        val keys = headers ?: firstRow.keys.toList()

        val table = PdfPTable(keys.size)
        table.widthPercentage = 100f
        table.headerRows = 1

        if (includeHeaders) {
            keys.forEach { key ->
                val headerCell = PdfPCell(Phrase(key, headerFont))
                headerCell.backgroundColor = BaseColor.GRAY
                headerCell.horizontalAlignment = Element.ALIGN_CENTER
                table.addCell(headerCell)
            }
        }

        data.forEach { item ->
            val rowMap = rowMapper(item)
            keys.forEach { key ->
                val cellValue = rowMap[key]?.toString() ?: ""
                table.addCell(PdfPCell(Phrase(cellValue, cellFont)))
            }
        }

        document.add(table)
        document.close()

        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "PDF saved!", Toast.LENGTH_LONG).show()
            openPdf(uri, context)
        }

    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

suspend fun <T> generatePdfFile(
    context: Context,
    data: List<T>,
    title: String,
    dateRange: String,
    headers: List<String>? = null,
    includeHeaders: Boolean = true,
    fileName: String = "report.pdf",
    rowMapper: (T) -> Map<String, Any?>
): File? {

    if (data.isEmpty()) {
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        }
        return null
    }

    return withContext(Dispatchers.IO) {
        try {
            val pdfFile = File(context.cacheDir, fileName)

            val document = Document(PageSize.A4.rotate(), 16f, 16f, 16f, 16f)
            val outputStream = pdfFile.outputStream()

            PdfWriter.getInstance(document, outputStream)
            document.open()

            val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)
            val headerFont = Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.WHITE)
            val cellFont = Font(Font.FontFamily.HELVETICA, 11f)

            document.add(
                Paragraph(title, titleFont).apply {
                    alignment = Element.ALIGN_CENTER
                }
            )

            document.add(Paragraph(dateRange))
            document.add(Paragraph(" "))

            val firstRow = rowMapper(data.first())
            val keys = headers ?: firstRow.keys.toList()

            val table = PdfPTable(keys.size).apply {
                widthPercentage = 100f
                headerRows = 1
            }

            if (includeHeaders) {
                keys.forEach { key ->
                    PdfPCell(Phrase(key, headerFont)).apply {
                        backgroundColor = BaseColor.GRAY
                        horizontalAlignment = Element.ALIGN_CENTER
                        table.addCell(this)
                    }
                }
            }

            data.forEach { item ->
                val rowMap = rowMapper(item)
                keys.forEach { key ->
                    table.addCell(
                        PdfPCell(
                            Phrase(rowMap[key]?.toString().orEmpty(), cellFont)
                        )
                    )
                }
            }

            document.add(table)
            document.close()
            outputStream.close()

            pdfFile

        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                AppToast.makeText(
                    context,
                    "Failed to generate PDF: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
            null
        }
    }
}

// generatePdfForUsersWithDevices
suspend fun generatePdfForUsersWithDevices(
    context: Context,
    data: List<UserWithDevices>,
    title: String = "Exported Data",
    dateRange: String,
    deviceHeaders: List<String>,
    fileName: String = "users_with_devices.pdf",
    deviceRowMapper: (Device) -> Map<String, Any?>
): File? {

    if (data.isEmpty()) {
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        }
        return null
    }

    return withContext(Dispatchers.IO) {
        try {
            val pdfFile = File(context.cacheDir, fileName)
            val outputStream = pdfFile.outputStream()

            val document = Document(PageSize.A4.rotate(), 16f, 16f, 16f, 16f)
            PdfWriter.getInstance(document, outputStream)

            document.open()

            val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)
            val headerFont = Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.WHITE)
            val cellFont = Font(Font.FontFamily.HELVETICA, 11f)

            // Title
            document.add(
                Paragraph(title, titleFont).apply {
                    alignment = Element.ALIGN_CENTER
                }
            )
            document.add(Paragraph(dateRange))
            document.add(Paragraph(" "))

            data.forEach { user ->
                // User info
                val userInfo = "Name: ${user.userName} | Email: ${user.email}"
                document.add(Paragraph(userInfo, cellFont))
                document.add(Paragraph(" "))

                val devices = user.devices
                if (!devices.isNullOrEmpty()) {

                    val table = PdfPTable(deviceHeaders.size).apply {
                        widthPercentage = 100f
                        headerRows = 1
                    }

                    // Headers
                    deviceHeaders.forEach { header ->
                        table.addCell(
                            PdfPCell(Phrase(header, headerFont)).apply {
                                backgroundColor = BaseColor.GRAY
                                horizontalAlignment = Element.ALIGN_CENTER
                                verticalAlignment = Element.ALIGN_MIDDLE
                            }
                        )
                    }

                    // Rows
                    devices.forEach { device ->
                        val rowMap = deviceRowMapper(device)
                        deviceHeaders.forEach { key ->
                            table.addCell(
                                PdfPCell(
                                    Phrase(rowMap[key]?.toString().orEmpty(), cellFont)
                                ).apply {
                                    verticalAlignment = Element.ALIGN_MIDDLE
                                }
                            )
                        }
                    }

                    document.add(table)
                    document.add(Paragraph(" "))
                }
            }

            document.close()
            outputStream.close()

            pdfFile

        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                AppToast.makeText(
                    context,
                    "Failed to generate PDF: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
            null
        }
    }
}


suspend fun exportUsersWithDevicesPdfToUri(
    context: Context,
    uri: Uri,
    data: List<UserWithDevices>,
    title: String = "Exported Data",
    dateRange: String,
    deviceHeaders: List<String>,
    deviceRowMapper: (Device) -> Map<String, Any?>,
) {
    if (data.isEmpty()) {
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val outputStream = context.contentResolver.openOutputStream(uri)
        ?: throw Exception("Unable to open output stream")

    val document = Document(PageSize.A4.rotate(), 16f, 16f, 16f, 16f)

    try {
        withContext(Dispatchers.IO) {
            PdfWriter.getInstance(document, outputStream)
        }

        document.open()

        val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)
        val headerFont = Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.WHITE)
        val cellFont = Font(Font.FontFamily.HELVETICA, 11f)

        val titleParagraph = Paragraph(title, titleFont).apply {
            alignment = Element.ALIGN_CENTER
        }
        document.add(titleParagraph)
        document.add(Paragraph(dateRange))
        document.add(Paragraph(" "))

        data.forEach { user ->
            // Add user name and email as paragraph
            val userInfo = "Name: ${user.userName} | Email: ${user.email}"
            document.add(Paragraph(userInfo, cellFont))
            document.add(Paragraph(" "))

            val devices = user.devices
            if (!devices.isNullOrEmpty()) {
                val deviceTable = PdfPTable(deviceHeaders.size).apply {
                    widthPercentage = 100f
                    headerRows = 1
                }

                // Add device table header
                deviceHeaders.forEach { header ->
                    val headerCell = PdfPCell(Phrase(header, headerFont)).apply {
                        backgroundColor = BaseColor.GRAY
                        horizontalAlignment = Element.ALIGN_CENTER
                        verticalAlignment = Element.ALIGN_MIDDLE
                    }
                    deviceTable.addCell(headerCell)
                }

                // Add device rows
                devices.forEach { device ->
                    val rowMap = deviceRowMapper(device)
                    deviceHeaders.forEach { key ->
                        val value = rowMap[key]?.toString() ?: ""
                        val cell = PdfPCell(Phrase(value, cellFont)).apply {
                            horizontalAlignment = Element.ALIGN_LEFT
                            verticalAlignment = Element.ALIGN_MIDDLE
                        }
                        deviceTable.addCell(cell)
                    }
                }

                document.add(deviceTable)
                document.add(Paragraph(" "))
            }

        }

        document.close()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "PDF saved!", Toast.LENGTH_LONG).show()
            openPdf(uri, context)
        }

    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

/*
suspend fun <T> exportPdfFile(
    context: Context,
    data: List<T>,
    fileName: String,
    title: String = "Exported Data",
    dateRange: String,
    headers: List<String>? = null,
    includeHeaders: Boolean = true,
    rowMapper: (T) -> Map<String, Any?>
) {
    if (data.isEmpty()) {
        AppToast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        return
    }

    val document = Document(PageSize.A4.rotate(), 16f, 16f, 16f, 16f)
    val dir = File(context.getExternalFilesDir(null), "pdfs")
    if (!dir.exists()) dir.mkdirs()
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val file = File(dir, "${fileName}_$timestamp.pdf")

    try {
        withContext(Dispatchers.IO) {
            PdfWriter.getInstance(document, FileOutputStream(file))
        }
        document.open()

        val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)
        val headerFont = Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.WHITE)
        val cellFont = Font(Font.FontFamily.HELVETICA, 11f)

        // Add title
        val titleParagraph = Paragraph(title, titleFont)
        titleParagraph.alignment = Element.ALIGN_CENTER
        document.add(titleParagraph)

        document.add(Paragraph(dateRange))
        document.add(Paragraph(" "))

        // Get first row structure
        val firstRow = rowMapper(data.first())
        val keys = headers ?: firstRow.keys.toList().sorted()

        val table = PdfPTable(keys.size)
        table.widthPercentage = 100f
        table.headerRows = 1

        // Header row
        if (includeHeaders) {
            keys.forEach { key ->
                val headerCell = PdfPCell(Phrase(key, headerFont))
                headerCell.backgroundColor = BaseColor.GRAY
                headerCell.horizontalAlignment = Element.ALIGN_CENTER
                headerCell.verticalAlignment = Element.ALIGN_MIDDLE
                table.addCell(headerCell)
            }
        }

        // Data rows
        data.forEach { item ->
            val rowMap = rowMapper(item)
            keys.forEach { key ->
                val value = rowMap[key]?.toString() ?: ""
                val cell = PdfPCell(Phrase(value, cellFont))
                cell.horizontalAlignment = Element.ALIGN_LEFT
                cell.verticalAlignment = Element.ALIGN_MIDDLE
                table.addCell(cell)
            }
        }

        document.add(table)
        document.close()

        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "PDF saved at: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

suspend fun exportUsersWithDevicesPdf(
    context: Context,
    data: List<UserWithDevices>,
    fileName: String,
    title: String = "Exported Data",
    dateRange: String,
    deviceHeaders: List<String>,
    deviceRowMapper: (Device) -> Map<String, Any?>,
) {
    if (data.isEmpty()) {
        AppToast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        return
    }

    val document = Document(PageSize.A4.rotate(), 16f, 16f, 16f, 16f)
    val dir = File(context.getExternalFilesDir(null), "pdfs")
    if (!dir.exists()) dir.mkdirs()

    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val file = File(dir, "${fileName}_$timestamp.pdf")

    try {
        withContext(Dispatchers.IO) {
            PdfWriter.getInstance(document, FileOutputStream(file))
        }
        document.open()

        val titleFont = Font(Font.FontFamily.HELVETICA, 18f, Font.BOLD)
        val headerFont = Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.WHITE)
        val cellFont = Font(Font.FontFamily.HELVETICA, 11f)

        val titleParagraph = Paragraph(title, titleFont).apply {
            alignment = Element.ALIGN_CENTER
        }
        document.add(titleParagraph)
        document.add(Paragraph(dateRange))
        document.add(Paragraph(" "))

        data.forEach { user ->
            // Add user name and email as paragraph
            val userInfo = "Name: ${user.userName} | Email: ${user.email}"
            document.add(Paragraph(userInfo, cellFont))
            document.add(Paragraph(" "))

            val devices = user.devices
            if (!devices.isNullOrEmpty()) {
                val deviceTable = PdfPTable(deviceHeaders.size).apply {
                    widthPercentage = 100f
                    headerRows = 1
                }

                // Add device table header
                deviceHeaders.forEach { header ->
                    val headerCell = PdfPCell(Phrase(header, headerFont)).apply {
                        backgroundColor = BaseColor.GRAY
                        horizontalAlignment = Element.ALIGN_CENTER
                        verticalAlignment = Element.ALIGN_MIDDLE
                    }
                    deviceTable.addCell(headerCell)
                }

                // Add device rows
                devices.forEach { device ->
                    val rowMap = deviceRowMapper(device)
                    deviceHeaders.forEach { key ->
                        val value = rowMap[key]?.toString() ?: ""
                        val cell = PdfPCell(Phrase(value, cellFont)).apply {
                            horizontalAlignment = Element.ALIGN_LEFT
                            verticalAlignment = Element.ALIGN_MIDDLE
                        }
                        deviceTable.addCell(cell)
                    }
                }

                document.add(deviceTable)
                document.add(Paragraph(" "))
            }

        }

        document.close()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "PDF saved at: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
            AppToast.makeText(context, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
*/

inline fun <reified T : Any> T.toSerializedMap(): Map<String, Any> {
    val map = mutableMapOf<String, Any>()
    T::class.memberProperties.forEach { prop ->
        val serializedName = prop.findAnnotation<SerializedName>()?.value
            ?: throw IllegalStateException("Missing @SerializedName for property: ${prop.name}")

        prop.get(this)?.let { map[serializedName] = it }
    }
    return map
}

