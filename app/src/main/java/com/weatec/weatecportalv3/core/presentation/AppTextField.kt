package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    onActionClicked: () -> Unit = {},
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    keyboardAction: ImeAction = ImeAction.Done,
    isEnabled: Boolean = true,
    readOnly: Boolean = false,
    multiLine: Boolean = false,
    height: Dp = dimensionResource(R.dimen.button_large_height),
    cornerShape: Shape = RoundedCornerShape(dimensionResource(R.dimen.padding_8)),
    borderColor: Color = MaterialTheme.colorScheme.onSurface,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    textStyle: TextStyle? = null,
    placeholderTextStyle: TextStyle? = null,
    errorMessage: String? = null,
    focusKey: String? = null,
    focusField: Flow<String>? = null,
    onFocusLost: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val focusRequester = remember { FocusRequester() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var wasFocused by remember { mutableStateOf(false) }
    val focusLostModifier = if (onFocusLost != null) {
        Modifier.onFocusChanged { focusState ->
            if (wasFocused && !focusState.isFocused) {
                onFocusLost()
            }
            wasFocused = focusState.isFocused
        }
    } else {
        Modifier
    }

    LaunchedEffect(errorMessage) {
        focusField?.collectLatest { key ->
            if (key == focusKey && !errorMessage.isNullOrEmpty()) {
                bringIntoViewRequester.bringIntoView()
                focusRequester.requestFocus()
            }
        }
    }

    val focusManager = LocalFocusManager.current

    var passwordVisible by remember { mutableStateOf(false) }

    val visualTransformation = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation()
        else -> visualTransformation
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (label != null) {
            Text(
                label, style = TextStyle(
                    color = if (isEnabled) LocalColors.current.dialogColor else LocalColors.current.dialogColor.copy(alpha = 0.5f),
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp
                ), modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester)
            )
        }
        Row(
            modifier = Modifier
                .height(height)
                .background(backgroundColor, shape = cornerShape)
                .border(
                    1.dp,
                    color = when {
                        errorMessage != null -> MaterialTheme.colorScheme.error
                        isFocused -> MaterialTheme.colorScheme.primary
                        else -> if (isEnabled) borderColor else borderColor.copy(alpha = 0.5f)
                    },
                    cornerShape
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }
            BasicTextField(
                modifier = Modifier
                .then(focusLostModifier)
                .weight(1f)
                .then(
                    if (!multiLine) Modifier.padding(horizontal = 6.dp)
                    else Modifier.fillMaxHeight().padding(horizontal = 6.dp).padding(vertical = 12.dp)
                )
                .focusRequester(focusRequester)
                .let {
                    if (label == null) it.bringIntoViewRequester(bringIntoViewRequester) else it
                },
//                modifier = if (!multiLine) {
//                    Modifier
//                        .weight(1f)
//                        .padding(horizontal = 6.dp)
//                        .focusRequester(focusRequester)
//                        .bringIntoViewRequester(bringIntoViewRequester)
//                } else {
//                    Modifier
//                        .weight(1f)
//                        .fillMaxHeight()
//                        .padding(horizontal = 6.dp)
//                        .padding(vertical = 12.dp)
//                        .focusRequester(focusRequester)
//                        .bringIntoViewRequester(bringIntoViewRequester)
//                },
                value = value,
                onValueChange = onValueChange,
                enabled = if (readOnly) false else isEnabled,
                readOnly = readOnly,
                textStyle = TextStyle(
                    color = if (isEnabled) MaterialTheme.colorScheme.onSurface else borderColor.copy(alpha = 0.5f),
                    fontSize = 14.sp,
                    fontFamily = primaryFontFamily,
                ).merge(textStyle),
                cursorBrush = SolidColor(borderColor),
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    if (!multiLine) {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 5.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty()) {
                                Placeholder(placeholder, placeholderTextStyle)
                            }
                            innerTextField()
                        }
                    } else {
                        if (value.isEmpty()) {
                            Placeholder(placeholder, placeholderTextStyle)
                        }
                        innerTextField()
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = keyboardAction
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onActionClicked()
                        focusManager.clearFocus()
                    },
                    onDone = {
                        onActionClicked()
                        focusManager.clearFocus()
                    },
                    onGo = {
                        onActionClicked()
                        focusManager.clearFocus()
                    }
                ),
                singleLine = !multiLine,
                visualTransformation = visualTransformation,
            )
            trailingIcon?.let { it() } ?: isPassword.takeIf { it }?.let {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        painter = if (passwordVisible) painterResource(R.drawable.ic_visibility_off) else painterResource(
                            R.drawable.ic_visibility
                        ),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } ?: run {
                Spacer(modifier = Modifier.width(10.dp))
            }

            /*if (trailingIcon != null) {
                trailingIcon()
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }*/
        }
        if (!errorMessage.isNullOrEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
//                modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_2))
            )
        }
    }
}
@Composable
private fun Placeholder(
    placeholder: String = "",
    placeholderTextStyle: TextStyle? = null,
) {
    Text(
        text = placeholder,
        style = TextStyle(
            fontFamily = primaryFontFamily,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        ).merge(placeholderTextStyle),
    )
}

@Preview(showBackground = true)
@Composable
private fun Preview() {

    WeatecTheme {
        Column(
            modifier = Modifier
                .background(Color.Green)
                .padding(20.dp)
        ) {
            AppTextField(
                value = "",
                onValueChange = {},
                placeholder = "Company Name",
            )

            AppTextField(
                value = "",
                onValueChange = {},
                placeholder = "Company Name",
                leadingIcon = {
                    Icon(Icons.Default.Home, contentDescription = null)
                }
            )

            AppTextField(
                value = "",
                onValueChange = {},
                placeholder = "Company Name",
                multiLine = true,
//                height = 100.dp
            )
        }
    }
}