package com.weatec.weatecportalv3.features.reports.presentation.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.activity.result.contract.ActivityResultContracts

data class ExportLaunchers(
 val pdfLauncher: (String) -> Unit,
 val csvLauncher: (String) -> Unit,
 val excelLauncher: (String) -> Unit
)

@Composable
fun rememberExportLaunchers(
 exportPdf: (Context, Uri) -> Unit,
 exportExcel: (Context, Uri) -> Unit,
 exportCsv: (Context, Uri) -> Unit = { _, _ -> }
): ExportLaunchers {
 val context = LocalContext.current

 // PDF launcher
 val pdfLauncher = rememberLauncherForActivityResult(
  contract = ActivityResultContracts.CreateDocument("application/pdf")
 ) { uri ->
  if (uri != null) exportPdf(context, uri)
 }

 // Excel launcher
 val excelLauncher = rememberLauncherForActivityResult(
  contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
 ) { uri ->
  if (uri != null) exportExcel(context, uri)
 }

 // csv launcher
 val csvLauncher = rememberLauncherForActivityResult(
  contract = ActivityResultContracts.CreateDocument("text/csv")
 ) { uri ->
  if (uri != null) exportCsv(context, uri)
 }

 // Return launchers as lambdas to simplify calling
 return ExportLaunchers(
  pdfLauncher = { fileName -> pdfLauncher.launch(fileName) },
  csvLauncher = { fileName -> csvLauncher.launch(fileName) },
  excelLauncher = { fileName -> excelLauncher.launch(fileName) }
 )
}
