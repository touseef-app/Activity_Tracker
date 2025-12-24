package com.weatec.weatecportalv3

import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog

/**
 * Created by Touseef Zia on 22/12/2025
 */

@Composable
fun BrowserScreen(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val nextUrl = request?.url.toString()
                        return !isUrlAllowed(context, nextUrl)
                    }
                }

                loadUrl(url.replace("http://","https://"))
            }
        }
    )
}

@Composable
fun BlockedPageScreen(url: String) {
    Box(
        modifier = Modifier
         .fillMaxSize()
         .padding(horizontal = dimensionResource(R.dimen.padding_screens))
         .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "This site is blocked",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = url,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun DefaultBrowserPrompt(
    onAction: () -> Unit,
    onCancel: () -> Unit
) {
    CustomAlertDialog(
        title = "Weatec Portal is not your default browser",
        message = "Do you want to set it as your default browser now?",
        actionTitle = "Set as Default",
        cancelTitle = "Cancel",
        actionColor = MaterialTheme.colorScheme.primary,
        onAction = onAction,
        onCancel = onCancel
    )
}

fun isUrlAllowed(context: Context, url: String): Boolean {
    val uri = url.toUri()
    val host = uri.host ?: return false

    val allowedHosts = context.resources
        .getStringArray(R.array.allowed_hosts)

    return allowedHosts.any { allowed ->
        host == allowed || host.endsWith(".$allowed")
    }
}