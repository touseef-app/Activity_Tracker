package com.example.weatec.core.presentation

import android.R.attr.text
import android.R.attr.textColor
import android.R.attr.textStyle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults.contentPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.ui.ThemedPreview


@Composable
fun AppFilledButton(
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(
//        disabledContainerColor = MaterialTheme.colorScheme.tertiary,
//        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
    ),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    onClick: () -> Unit,
) = Button(
    modifier = modifier
        .then(Modifier.height(dimensionResource(id = R.dimen.button_large_height))),
    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_8)),
    onClick = onClick,
    enabled = enabled,
    contentPadding = contentPadding,
    colors = colors,
) {
    Text(
        text = text,
        color = Color.White/*MaterialTheme.colorScheme.onSurface*/,
        style = MaterialTheme.typography.headlineLarge
    )
}

//@Composable
//fun AppFilledButtonSmall(
//    modifier: Modifier = Modifier,
//    text: String,
//    enabled: Boolean = true,
//    colors: ButtonColors = ButtonDefaults.buttonColors(
//        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
//        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
//    ),
//    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
//    onClick: () -> Unit,
//) = Button(
//    modifier = modifier.height(dimensionResource(id = R.dimen.button_small_height)),
//    shape = MaterialTheme.shapes.extraSmall,
//    onClick = onClick,
//    enabled = enabled,
//    contentPadding = contentPadding,
//    colors = colors,
//) {
//    Text(
//        text = text,
//        style = MaterialTheme.typography.bodyMedium
//    )
//}

@Composable
fun AppTextButton(
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    textStyle: TextStyle = MaterialTheme.typography.bodySmall.copy(
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    ),
    colors: ButtonColors = ButtonColors(
        contentColor = MaterialTheme.colorScheme.primary,
        containerColor = MaterialTheme.colorScheme.surface,
        disabledContentColor = MaterialTheme.colorScheme.primary,
        disabledContainerColor = MaterialTheme.colorScheme.surface
    ),
    onClick: () -> Unit,
) = TextButton(
    modifier = modifier,
    enabled = enabled,
    onClick = onClick,
    colors = colors,
//    shape = MaterialTheme.shapes.small,
    contentPadding = contentPadding
) {
    Text(
        text = text,
        style = textStyle
    )
}

@Composable
fun TonalButton(
    modifier: Modifier = Modifier.height(dimensionResource(id = R.dimen.button_large_height)),
    textModifier: Modifier = Modifier,
    text: String,
    textStyle: TextStyle = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.W700, textAlign = TextAlign.Center),
    icon: @Composable (() -> Unit)? = null,
    iconAlignment: Alignment = Alignment.CenterStart,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White//MaterialTheme.colorScheme.surface
    ),
    border: BorderStroke? = null,
    contentAlignment: Alignment = Alignment.Center,
    isEnabled: Boolean = true,
    onClick: () -> Unit
) = FilledTonalButton(
    modifier = modifier,
    contentPadding = contentPadding,
    shape = RoundedCornerShape(dimensionResource(R.dimen.padding_8)),
    onClick = { if (isEnabled) { onClick() } },
    colors = colors,
    border = border
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = contentAlignment
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .fillMaxHeight()
                .align(iconAlignment),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.invoke()
        }
        Text(
            modifier = textModifier,
            text = text,
            textAlign = TextAlign.Center,
            style = textStyle/*MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.W700, textAlign = TextAlign.Center)*/
        )
    }
}

@Composable
fun CircularFloatingActionButton(
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) = FloatingActionButton(
    modifier = modifier.size(size),
    shape = CircleShape,
    onClick = onClick,
    containerColor = containerColor,
    contentColor = contentColor,
    content = content
)

//@Composable
//fun RoundedFloatingActionButton(
//    modifier: Modifier = Modifier,
//    size: Dp = 40.dp,
//    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
//    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
//    onClick: () -> Unit,
//    content: @Composable () -> Unit
//) = FloatingActionButton(
//    modifier = modifier.size(size),
//    shape = MaterialTheme.shapes.small,
//    onClick = onClick,
//    containerColor = containerColor,
//    contentColor = contentColor,
//    content = content
//)
//
//@Composable
//fun RoundedFilledIconButton(
//    modifier: Modifier = Modifier,
//    enabled: Boolean = true,
//    onClick: () -> Unit,
//    content: @Composable () -> Unit
//) {
//    FilledIconButton(
//        modifier = modifier,
//        enabled = enabled,
//        shape = MaterialTheme.shapes.extraSmall,
//        onClick = onClick,
//        content = content
//    )
//}

//@Composable
//fun RoundedOutlinedIconButton(
//    modifier: Modifier = Modifier,
//    enabled: Boolean = true,
//    colors: IconButtonColors = IconButtonDefaults.outlinedIconButtonColors(
//        contentColor = MaterialTheme.colorScheme.primary,
//    ),
//    borderStroke: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
//    onClick: () -> Unit,
//    content: @Composable () -> Unit
//) {
//    OutlinedIconButton(
//        modifier = modifier,
//        enabled = enabled,
//        shape = MaterialTheme.shapes.extraSmall,
//        border = borderStroke,
//        colors = colors,
//        onClick = onClick,
//        content = content
//    )
//}

@Composable
fun AppOutlinedFilledButton(
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
    shape: Shape = RoundedCornerShape(dimensionResource(R.dimen.padding_8)),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.primary,
        containerColor = Color.Transparent,
    ),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
//    textColor: Color = MaterialTheme.colorScheme.primary,
    textStyle: TextStyle? = null,
    border: BorderStroke? = BorderStroke(
        width = 2.dp,
        color = MaterialTheme.colorScheme.primary,
    ),
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = modifier.then(Modifier.height(dimensionResource(R.dimen.button_large_height))),
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        content = {
            Text(
                modifier = textModifier,
                text = text,
                style = MaterialTheme.typography.headlineLarge.merge(
                    color = MaterialTheme.colorScheme.primary
                ).merge(textStyle)
            )
        }
    )
}

@Preview
@Composable
private fun PreviewButtons() {
    ThemedPreview {
        Surface {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppFilledButton(text = "Filled Button") {

                }

//                AppFilledButtonSmall(text = "Filled Button Small") {
//
//                }

                AppFilledButton(text = "Filled Button Disabled", enabled = false) {

                }

                AppTextButton(text = "Text Button") {

                }

//                TonalButton(
//                    onClick = { },
//                    modifier = Modifier
//                        .width(70.dp)
//                        .size(36.dp),
//                    contentPadding = PaddingValues(horizontal = 8.dp)
//                ) {
//                    Icon(
//                        Icons.Rounded.Email,
//                        contentDescription = "email",
//                        modifier = Modifier.size(16.dp)
//                    )
//                }

//                FloatingActionButton(
//                    modifier = Modifier.height(dimensionResource(id = R.dimen.button_small_height)),
//                    onClick = { /*TODO*/ }
//                ) {
//
//                }

                AppOutlinedFilledButton(
                    text = "Outline",
                    onClick = { /*TODO*/ }
                )

                TonalButton(
                    text = stringResource(R.string.send_and_save),
                    contentPadding = PaddingValues(4.dp),
                    icon = {
                        Icon(
                            Icons.Default.ArrowDropDown,
                            modifier = Modifier.size(24.dp),
                            contentDescription = "drawable_icons",
                            tint = Color.White
                        )
                    },
                    iconAlignment = Alignment.CenterEnd,
                    onClick = { },
                    modifier = Modifier
                        .height(dimensionResource(id = R.dimen.button_large_height)),
                )
            }
        }
    }
}