package com.example.weatec.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.weatec.R

@Composable
fun AppTextField(
    modifier: Modifier = Modifier,
    value: String,
    isEnabled: Boolean = true,
    placeHolderText: String?,
    allowOnlyCharacters: Boolean = false,
    maxCharacters: Int = 50,
    action: ImeAction = ImeAction.Done,
    keyboardType: KeyboardType = KeyboardType.Text,
    callBack: (String) -> Unit?,
    maxLines: Int = 1,
    colors: TextFieldColors = TextFieldDefaults.colors(
        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
        unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = Color.Black,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    ),
    textFieldHeight: Dp? = null,
    isPasswordField: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        textAlign = TextAlign.Start,
        color = MaterialTheme.colorScheme.tertiary,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    ),
    hintTextStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        textAlign = TextAlign.Start,
        color = MaterialTheme.colorScheme.onSurface,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    ),
    isTextStyleMediumOrBold: Boolean = false,
    onDoneClicked: (() -> Unit?)? = null,
    onFocusChanged: ((FocusState) -> Unit?)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val passwordField by remember { mutableStateOf(isPasswordField) }
    OutlinedTextField(
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier
            .height(dimensionResource(id = R.dimen.button_large_height))
            .fillMaxWidth()
            .onFocusChanged {
                onFocusChanged?.invoke(it)
            },
        enabled = isEnabled,
        value = value,
        onValueChange = {
            callBack.invoke(it)
        },
        colors = colors,
        maxLines = maxLines,
        singleLine = maxLines <= 1,
        keyboardOptions = KeyboardOptions(imeAction = action, keyboardType = keyboardType),
        keyboardActions = KeyboardActions(onSearch = {
            keyboardController?.hide()
            focusManager.clearFocus()
        }, onDone = {
            keyboardController?.hide()
            focusManager.clearFocus()
            onDoneClicked?.invoke()
        }, onGo = {
            keyboardController?.hide()
            focusManager.clearFocus()
            onDoneClicked?.invoke()
        }),
        textStyle = textStyle,
        placeholder = {
            Text(text = placeHolderText ?: "", style = hintTextStyle)
        },
        visualTransformation = if (passwordField) PasswordVisualTransformation() else VisualTransformation.None,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon
    )
}
