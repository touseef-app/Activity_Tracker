package com.weatec.weatecportalv3

import android.content.Context
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.HeadingWithText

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

                loadUrl(url.replace("http://", "https://"))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedPageScreen(url: String) {
    val isDarkTheme = isSystemInDarkTheme()
    val activity = LocalContext.current as ComponentActivity
    val tooltipState = rememberTooltipState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(R.dimen.padding_screens))
            .padding(vertical = 60.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(40.dp)
            ) {
                Image(
                    painterResource(if (isDarkTheme) R.drawable.logo_drawer_dark else R.drawable.logo_drawer),
                    contentDescription = "",
                    modifier = Modifier
                        .padding(40.dp)
                        .fillMaxWidth(),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "This link can’t be viewed in the app.",
                    style = MaterialTheme.typography.titleLarge.copy(
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                HeadingWithText(
                    modifier = Modifier,
                    headingText = "Domain:",
                    text = url.toUri().host ?: "",
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp
                    ),
                    textStyle = TextStyle(
                        fontSize = 15.sp
                    )
                )
                Row {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = "Link:",
                        text = url,
                        headingTextStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        ),
                        textStyle = TextStyle(
                            fontSize = 15.sp
                        )
                    )

                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            TooltipAnchorPosition.Above,4.dp),
                        tooltip = {
                            PlainTooltip {
                                Text("Copy link")
                            }
                        },
                        state = tooltipState
                    ) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(url))
                                Toast.makeText(context, "Link copied", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_copy),
                                contentDescription = "Copy link",
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                }
            }

            AppFilledButton(text = stringResource(R.string.close), modifier = Modifier.fillMaxWidth()) {
                activity.onBackPressedDispatcher.onBackPressed()
            }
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
    val actualUrl = extractRealUrl(url)
    val uri = actualUrl.toUri()

    val host = uri.host ?: return false

    val allowedHosts = context.resources
        .getStringArray(R.array.allowed_hosts)

    return allowedHosts.any { allowed ->
        host == allowed || host.endsWith(".$allowed")
    }
}

fun extractRealUrl(url: String): String {
    val uri = url.toUri()

    // Google redirect links: https://www.google.com/url?q=REAL_URL
    if (uri.host?.contains("google.com") == true) {
        val realUrl = uri.getQueryParameter("q")
        if (!realUrl.isNullOrEmpty()) {
            return Uri.decode(realUrl)
        }
    }

    return url
}