import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreenshot(url: String, onBitmapCaptured: (Bitmap, String?, String?) -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(url) {
        suspendCancellableCoroutine<Unit> { continuation ->
            val activity = context as ComponentActivity
            val container = FrameLayout(context).apply {
                layoutParams = FrameLayout.LayoutParams(1080, 1920)
                visibility = View.GONE
            }
            var isResumed = false
            val webView = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.userAgentString =
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90 Safari/537.36"

                layout(0, 0, 1080, 1920)
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        if (isResumed) return
                        isResumed = true

                        view?.evaluateJavascript(
                            """
            (function() {
                var meta = document.querySelector('meta[name="description"]');
                return meta ? meta.getAttribute("content") : "";
            })();
            """
                        ) { description ->
                            postDelayed({
                                val b = Bitmap.createBitmap(
                                    width, height, Bitmap.Config.ARGB_8888
                                )
                                val canvas = android.graphics.Canvas(b)
                                draw(canvas)

                                bitmap = b
                                onBitmapCaptured(b, view.title, description.trim('"'))
                                // Clean up
                                container.removeAllViews()
                                (container.parent as? FrameLayout)?.removeView(container)
                                if (continuation.isActive) {
                                    continuation.resume(Unit)
                                }
                            }, 800) // Give time for rendering

                        }
                    }
                }
            }

            container.addView(webView)
            activity.addContentView(container, container.layoutParams)
            webView.loadUrl(url)
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Inside
            )
        } else {
            CircularProgressIndicator()
        }
    }
}
