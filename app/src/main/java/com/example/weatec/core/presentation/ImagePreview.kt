package com.example.weatec.core.presentation

import android.graphics.Bitmap
import android.view.View
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter.State.Empty.painter
import com.example.weatec.R
import com.example.weatec.ui.theme.primaryFontFamily
import com.jvziyaoyao.scale.image.viewer.ImageViewer
import com.jvziyaoyao.scale.zoomable.zoomable.ZoomableGestureScope
import com.jvziyaoyao.scale.zoomable.zoomable.ZoomableView
import com.jvziyaoyao.scale.zoomable.zoomable.rememberZoomableState
import kotlinx.coroutines.launch

@Composable
fun ImagePreview(image: Bitmap, onBackClick: () -> Unit = {}) {

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val scale = remember { mutableStateOf(1f) }
        val offset = remember { mutableStateOf(Offset.Zero) }
        val context = LocalContext.current

        CustomElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    top = paddingTop,
                    bottom = paddingBottom.times(2.0f) + paddingTop
                ), shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        "Image Preview",
                        modifier = Modifier,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    IconButton(
                        onBackClick,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                ZoomableImage(image, modifier = Modifier.fillMaxSize())
//                val painter = painterResource(id = R.drawable.light_02)
//                val state = rememberZoomableState()
//                ZoomableView(state = state) {
//                    Image(
//                        modifier = Modifier.fillMaxSize(),
//                        bitmap = image.asImageBitmap(),
//                        contentDescription = null,
//                    )
//                }

//                AndroidView(factory = {
//                    ImageViewer
//                        .from(context, "imageUrl")
//                        .show()
//                })

//                Box(
//                    modifier = Modifier.fillMaxSize().clip(RectangleShape)
//                ) {
//                    Image(
//                        bitmap = image.asImageBitmap(),
//                        contentDescription = null,
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .graphicsLayer(
//                                scaleX = scale.value,
//                                scaleY = scale.value,
//                                translationX = offset.value.x,
//                                translationY = offset.value.y
//                            )
//                            .pointerInput(Unit) {
//                                detectTransformGestures { _, pan, zoom, _ ->
//                                    scale.value *= zoom
//                                    offset.value += pan
//                                }
//                            },
//                        contentScale = ContentScale.Fit
//                    )
//                }
            }
        }
    }
}

@Composable
fun ZoomableImage(
    imageUrl: Bitmap,
    modifier: Modifier = Modifier
) {
    val scale = remember { mutableFloatStateOf(1f) }
    val offset = remember { mutableStateOf(Offset.Zero) }

    val maxScale = 4f
    val minScale = 1f

    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { containerSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale.floatValue * zoom).coerceIn(minScale, maxScale)
                    val oldScale = scale.floatValue
                    scale.floatValue = newScale

                    val maxX = (containerSize.width * (newScale - 1)) / 2f
                    val maxY = (containerSize.height * (newScale - 1)) / 2f

                    val newOffset = offset.value + pan
                    val clampedX = newOffset.x.coerceIn(-maxX, maxX)
                    val clampedY = newOffset.y.coerceIn(-maxY, maxY)
                    offset.value = Offset(clampedX, clampedY)
                }
            }
            .graphicsLayer(
                scaleX = scale.floatValue,
                scaleY = scale.floatValue,
                translationX = offset.value.x,
                translationY = offset.value.y
            )
            .clipToBounds()
    ) {
//        AsyncImage(
//            model = imageUrl,
//            contentDescription = null,
//            contentScale = ContentScale.Fit,
//            modifier = Modifier.fillMaxSize()
//        )
        Image(
            bitmap = imageUrl.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}