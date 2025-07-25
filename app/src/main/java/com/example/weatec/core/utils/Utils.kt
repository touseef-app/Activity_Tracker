package com.example.weatec.core.utils

import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import android.os.Build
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
import java.text.DateFormatSymbols
import java.text.ParseException
import java.time.Month
import java.time.Year
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import android.content.pm.PackageManager
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.pdf.PrintedPdfDocument
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.PopupWindow
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.ActivityCompat
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.ui.theme.DeepAquaText
import com.example.weatec.ui.theme.Neutral0
import com.example.weatec.ui.theme.Neutral10
import com.example.weatec.ui.theme.Neutral90
import com.example.weatec.ui.theme.Primary70
import java.io.IOException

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

////////////////////////////////////////////////////////////////////////////////////////////////////

fun generatePdfFile(context: Context, fileName: String, heading: String, bodyText: String, tableData: List<ReportData>) {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)

    val canvas = page.canvas
    val headingPaint = Paint().apply {
        textSize = 22f
        isFakeBoldText = true
    }

    val textPaint = Paint().apply {
        textSize = 14f
    }

    val tableHeaderPaint = Paint().apply {
        color = Primary70.toArgb()
    }

    val borderPaint = Paint().apply {
        color = Neutral90.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    val cellPadding = 10f
    val columnWidths = listOf(270f, 270f/*, 180f*/)

    var y = 50f

    // Draw heading
    canvas.drawText(heading, 30f, y, headingPaint)
    y += headingPaint.descent() - headingPaint.ascent() + 20f

    // Draw body text
    bodyText.lines().forEach { line ->
        canvas.drawText(line, 30f, y, textPaint)
        y += textPaint.descent() - textPaint.ascent() + 10f
    }

    y += 20f

    // Table start
    val startX = 30f
    var currentY = y
    val rowHeight = 40f

    // Draw table header background
    canvas.drawRect(startX, currentY, startX + columnWidths.sum(), currentY + rowHeight, tableHeaderPaint)

    // Draw table header text
    val headers = listOf("Types", "Count"/*, "Column 3"*/)
    var cellStartX = startX
    headers.forEachIndexed { index, header ->
        canvas.drawText(header, cellStartX + cellPadding, currentY + rowHeight / 2 + 5f, textPaint)
        cellStartX += columnWidths[index]
    }

    // Draw header row border
    canvas.drawRect(startX, currentY, startX + columnWidths.sum(), currentY + rowHeight, borderPaint)
    currentY += rowHeight

    // Draw rows
    for (row in tableData) {
        cellStartX = startX
        val values = listOf(row.name.toString(), row.count.toString()/*, row.shortName.toString()*/)
        values.forEachIndexed { index, value ->
            val alignedX = if (index == 1) {
                // Right align last column
                cellStartX + columnWidths[index] - textPaint.measureText(value) - cellPadding
            } else {
                // Left align
                cellStartX + cellPadding
            }
            canvas.drawText(value, alignedX, currentY + rowHeight / 2 + 5f, textPaint)
            cellStartX += columnWidths[index]
        }

        // Row border
        canvas.drawRect(startX, currentY, startX + columnWidths.sum(), currentY + rowHeight, borderPaint)
        currentY += rowHeight
    }

    pdfDocument.finishPage(page)

    saveToPdf(context, pdfDocument, fileName)
}

fun saveToPdf(context: Context, pdfDocument: PdfDocument, fileName: String){

    val fileNameWithExt = if (fileName.endsWith(".pdf")) fileName else "$fileName.pdf"

    try {
        val outputStream: OutputStream?
        var savedFilePath: String? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileNameWithExt)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                contentValues
            )

            outputStream = uri?.let {
                context.contentResolver.openOutputStream(it)?.also {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    context.contentResolver.update(uri, contentValues, null, null)
                    savedFilePath = "${Environment.DIRECTORY_DOCUMENTS}/$fileNameWithExt"
                }
            }
        } else {
            // Check for permissions (below Android 10)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED
            ) {
                val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                if (!documentsDir.exists()) documentsDir.mkdirs()

                val file = File(documentsDir, fileNameWithExt)
                outputStream = FileOutputStream(file)
                savedFilePath = file.absolutePath
            } else {
                Toast.makeText(context, "Storage permission required", Toast.LENGTH_LONG).show()
                return
            }
        }

        outputStream?.use {
            pdfDocument.writeTo(it)
            Toast.makeText(
                context,
                "PDF saved successfully: $savedFilePath",
                Toast.LENGTH_LONG
            ).show()
        } ?: run {
            Toast.makeText(context, "Failed to create PDF file", Toast.LENGTH_SHORT).show()
        }

    } catch (e: Exception) {
        Toast.makeText(context, "Error saving PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    } finally {
        pdfDocument.close()
    }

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


////////////////////////////////////////////////////////////////////////////////////////////////////

fun generatePdfFromHtml(context: Context, htmlContent: String, fileName: String) {
    val webView = WebView(context)

    webView.settings.javaScriptEnabled = false
    webView.settings.setSupportZoom(false)

    // Invisible container to attach WebView and make lifecycle work
    val container = FrameLayout(context)
    container.layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    container.addView(webView)

    // Create a popup window to attach the container (invisible)
    val popupWindow = PopupWindow(container, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    popupWindow.showAtLocation(container, Gravity.NO_GRAVITY, 0, 0)

    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            Log.d("PDF", "onPageFinished")

            webView.viewTreeObserver.addOnGlobalLayoutListener(object :
                ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    webView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    Log.d("PDF", "onGlobalLayout triggered")

                    // ✅ Add a delay before generating PDF to allow rendering
                    Handler(Looper.getMainLooper()).postDelayed({
                        createPdfFromWebView(context, webView, fileName)
                        popupWindow.dismiss()
                    }, 2500) // Try 500ms; increase if needed
                }
            })
        }

    }

    webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
}


fun createPdfFromWebView(context: Context, webView: WebView, fileName: String) {
    Log.d("PDF","in createPdfFromWebView")

    val width = webView.measuredWidth.takeIf { it > 0 } ?: 595
    val height = webView.measuredHeight.takeIf { it > 0 } ?: 842

    val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
    Log.d("PDF","before webView.draw")

    val document = PdfDocument()
    val page = document.startPage(pageInfo)
    webView.draw(page.canvas)
    document.finishPage(page)

    val dir = File(context.getExternalFilesDir(null), "pdfs")
    if (!dir.exists()) dir.mkdirs()

    val file = File(dir, "$fileName.pdf")

    try {
        FileOutputStream(file).use {
            document.writeTo(it)
        }
        Log.d("PDF","PDF saved at: ${file.absolutePath}")
        Toast.makeText(context, "PDF saved at: ${file.absolutePath}", Toast.LENGTH_LONG).show()
    } catch (e: IOException) {
        Log.d("PDF","Error saving PDF: ${e.message}")
        Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_LONG).show()
    } finally {
        document.close()
    }
}





/*
fun createPdfFromWebView(context: Context, webView: WebView, fileName: String) {
    val fileNameWithExt = if (fileName.endsWith(".pdf")) fileName else "$fileName.pdf"

    val documentsDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
    } else {
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
    }!!

    if (!documentsDir.exists()) {
        if (!documentsDir.mkdirs()) {
            Toast.makeText(context, "Cannot create folder: ${documentsDir.absolutePath}", Toast.LENGTH_LONG).show()
            return
        }
    }

    val pdfFile = File(documentsDir, fileNameWithExt)

    try {
        FileOutputStream(pdfFile).use { outputStream ->
            val attributes = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()

            val pdfDocument = PrintedPdfDocument(context, attributes)

            val pageInfo = PdfDocument.PageInfo.Builder(
                webView.measuredWidth,
                webView.measuredHeight,
                1
            ).create()

            val page = pdfDocument.startPage(pageInfo)
            webView.draw(page.canvas)
            pdfDocument.finishPage(page)

            pdfDocument.writeTo(outputStream)
            pdfDocument.close()

            Toast.makeText(context, "PDF saved: ${pdfFile.absolutePath}", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error saving PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}
fun buildHtmlContent(heading: String, bodyText: String, tableData: List<ReportData>): String {
    val rows = tableData.joinToString("") {
        """
        <tr>
            <td>${it.name ?: ""}</td>
            <td style="text-align:right;">${it.count ?: 0}</td>
        </tr>
        """.trimIndent()
    }

    return """
    <html>
    <head>
        <style>
            body { font-family: sans-serif; padding: 20px; }
            h1 { font-size: 24px; }
            p { font-size: 14px; margin-bottom: 20px; }
            table {
                width: 100%;
                border-collapse: collapse;
            }
            th {
                background-color: #1976D2;
                color: white;
                padding: 10px;
                text-align: left;
            }
            td {
                padding: 10px;
                border: 1px solid #cccccc;
            }
        </style>
    </head>
    <body>
        <h1>$heading</h1>
        <p>$bodyText</p>
        <table>
            <thead>
                <tr><th>Type</th><th>Count</th></tr>
            </thead>
            <tbody>
                $rows
            </tbody>
        </table>
    </body>
    </html>
    """.trimIndent()
}*/











////////////////////////////////////////////////////////////////////////////////////////////////////


/*fun generatePdfFromHtmlToFile(
    context: Context,
    fileName: String,
    htmlContent: String,
    onFinished: (Boolean, String?) -> Unit
) {
    val webView = WebView(context)
    webView.settings.javaScriptEnabled = false
    webView.setBackgroundColor(Neutral10.toArgb())

    webView.layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    webView.loadDataWithBaseURL(null, htmlContent, "text/HTML", "UTF-8", null)

    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    val width = 595
                    val height = 842

                    webView.measure(
                        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    )
                    webView.layout(0, 0, width, webView.measuredHeight)

                    val pdfDocument = PrintedPdfDocument(
                        context,
                        PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                    )

                    val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
                    val page = pdfDocument.startPage(pageInfo)
                    val canvas = page.canvas

                    webView.draw(canvas)

                    pdfDocument.finishPage(page)

                    val fileNameWithExt = if (fileName.endsWith(".pdf")) fileName else "$fileName.pdf"
                    val savedFilePath: String
                    val outputStream: OutputStream?

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val contentValues = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileNameWithExt)
                            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
                            put(MediaStore.MediaColumns.IS_PENDING, 1)
                        }

                        val uri = context.contentResolver.insert(
                            MediaStore.Files.getContentUri("external"),
                            contentValues
                        )

                        if (uri != null) {
                            outputStream = context.contentResolver.openOutputStream(uri)
                            contentValues.clear()
                            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                            context.contentResolver.update(uri, contentValues, null, null)
                            savedFilePath = "${Environment.DIRECTORY_DOCUMENTS}/$fileNameWithExt"
                        } else {
                            onFinished(false, null)
                            Toast.makeText(context, "Failed to create PDF file", Toast.LENGTH_SHORT).show()
                            return@postDelayed
                        }

                    } else {
                        val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                        if (!documentsDir.exists()) documentsDir.mkdirs()
                        val file = File(documentsDir, fileNameWithExt)
                        outputStream = FileOutputStream(file)
                        savedFilePath = file.absolutePath
                    }

                    outputStream?.use {
                        pdfDocument.writeTo(it)
                        onFinished(true, savedFilePath)
                        Toast.makeText(context, "PDF saved to: $savedFilePath", Toast.LENGTH_LONG).show()
                    } ?: run {
                        onFinished(false, null)
                        Toast.makeText(context, "Failed to write PDF", Toast.LENGTH_SHORT).show()
                    }

                    pdfDocument.close()

                } catch (e: Exception) {
                    e.printStackTrace()
                    onFinished(false, null)
                    Toast.makeText(context, "PDF error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                } finally {
                    webView.destroy()
                }
            }, 800) // Delay increased to allow render
        }
    }
}*/

fun generateHtmlContent(title: String, bodyText: String, tableData: List<ReportData>): String {
    val tableRows = tableData.joinToString("") { data ->
        """
        <tr>
            <td style="padding: 8px; border: 1px solid #ccc;">${data.name ?: ""}</td>
            <td style="padding: 8px; border: 1px solid #ccc; text-align: right;">${data.count ?: ""}</td>
        </tr>
        """
    }

    return """
        <html>
        <head>
            <meta charset="utf-8">
            <style>
                body { font-family: sans-serif; padding: 16px; }
                h1 { font-size: 20px; margin-bottom: 10px; }
                p { margin-bottom: 20px; }
                table { border-collapse: collapse; width: 100%; }
                th {
                    background-color: #3f51b5;
                    color: white;
                    padding: 8px;
                    border: 1px solid #ccc;
                    text-align: left;
                }
            </style>
        </head>
        <body>
            <h1>$title</h1>
            <p>${bodyText.replace("\n", "<br>")}</p>
            <table>
                <tr>
                    <th>Type</th>
                    <th>Count</th>
                </tr>
                $tableRows
            </table>
        </body>
        </html>
    """.trimIndent()
}



