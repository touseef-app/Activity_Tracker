package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R

@Composable
fun SearchTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    label: String? = null,
    color: Color = Color.White,
    onActionClicked: () -> Unit = {},
) {
    AppTextField(
        value,
        onValueChange,
        label = label,
        placeholder = placeholder,
        modifier = modifier,
        height = 40.dp,
        borderColor = color,
        backgroundColor = Color.Transparent,
        textStyle = TextStyle(
            color = color,
            fontSize = 12.sp
        ),
        placeholderTextStyle = TextStyle(
            color = color,
            fontSize = 12.sp
        ),
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.dash_ic_search),
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .padding(start = 10.dp)
            )
        },
        keyboardAction = ImeAction.Search,
        onActionClicked = onActionClicked
    )
}