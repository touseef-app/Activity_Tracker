import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * JS bridge exposed to the WebView. Methods annotated with @JavascriptInterface
 * are callable from JS.
 */
class QuillBridge(
    val onTextChanged: (String) -> Unit
) {
    @JavascriptInterface
    fun onContentChange(text: String) {
        onTextChanged(text)
    }
}

/**
 * Simple Compose-friendly WebView editor component backed by Quill.
 *
 * @param initialHtml optional initial content to load after the page loads
 * @param onContentChanged called on text-change with the current HTML
 * @param modifier standard Modifier
 * @param onLinkClick optional called when a link inside editor is clicked
 * @param requestGetHtmlFlow a Flow<Unit> you can emit to request current HTML inside webview.
 */
@SuppressLint("JavascriptInterface", "SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun WebViewQuillEditor(
    modifier: Modifier = Modifier,
    initialHtml: String? = null,
    onLinkClick: ((String) -> Unit)? = null,
    insertPlaceholder: String? = null,
    onHtmlReceived: ((String) -> Unit)? = null,
    isDarkTheme: Boolean
) {

    val bridge = remember {
        QuillBridge(
            onTextChanged = { html -> onHtmlReceived?.invoke(html) },
        )
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(insertPlaceholder) {
        if (insertPlaceholder != null) {
            val escaped = JSONObject.quote(insertPlaceholder)
            webViewRef?.evaluateJavascript("window.insertPlaceholder($escaped);", null)
        }
    }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT // for example
                )

                isVerticalScrollBarEnabled = true
                overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
//                setOnTouchListener { v, event ->
//                    v.parent.requestDisallowInterceptTouchEvent(true)
//                    false
//                }

                setOnTouchListener { v, event ->
//                    when (event.action) {
//                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> v.parent.requestDisallowInterceptTouchEvent(
//                            true
//                        )
//
//                        MotionEvent.ACTION_UP -> v.parent.requestDisallowInterceptTouchEvent(false)
//                    }
//                    false
                    val screenWidth = v.resources.displayMetrics.widthPixels
                    val touchX = event.x
                    when (event.action) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                            if (touchX < screenWidth / 2) {
                                // Left half → child handles scroll
                                v.parent.requestDisallowInterceptTouchEvent(true)
                            } else {
                                // Right half → parent handles scroll
                                v.parent.requestDisallowInterceptTouchEvent(false)
                            }
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            v.parent.requestDisallowInterceptTouchEvent(false)
                        }
                    }
                    false

                }

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                // optional: allow debugging while developing
                WebView.setWebContentsDebuggingEnabled(true)

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        super.onPageFinished(view, url)

                        if (isDarkTheme) {
                            evaluateJavascript("applyDarkMode()", null)
                        }

                        initialHtml?.let { html ->
                            val escaped = JSONObject.quote(html)
                            evaluateJavascript("window.setHtml($escaped);", null)
                        }
                    }
                }

                addJavascriptInterface(bridge, "AndroidBridge")

                loadUrl("file:///android_asset/editor.html")
            }.also { webViewRef = it }
        },
        update = { webview ->
            webViewRef = webview
//            if (requestGetHtml != null && onHtmlReceived != null) {
//                println("before requestGetHtml")
//                scope.launch {
//                    requestGetHtml.collect {
//                        println("requestGetHtml")
//                        webview.evaluateJavascript("window.requestHtmlToAndroid();", null)
//                    }
//                }
//            }
//            if (insertPlaceholder != null) {
//                scope.launch {
//                    insertPlaceholder.collect {
//                        val escaped = JSONObject.quote(it)
//                        webview.evaluateJavascript("window.insertPlaceholder($escaped);", null)
//                    }
//                }
//            }
        },
        modifier = modifier
    )
}

///** Helper to set HTML string programmatically later */
//fun WebView.setEditorHtml(html: String) {
//    val escaped = org.json.JSONObject.quote(html)
//    this.post {
//        this.evaluateJavascript("window.setHtml($escaped);", null)
//    }
//}
//
///** Helper to request current HTML (will call AndroidBridge.onGetHtml(html)) */
//fun WebView.requestEditorHtml() {
//    this.post {
//        this.evaluateJavascript("window.requestHtmlToAndroid();", null)
//    }
//}
