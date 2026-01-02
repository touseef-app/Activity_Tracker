package com.weatec.weatecportalv3.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R

@Composable
fun ImageError() {
    NoContentView(
        "Sorry Cannot Load Page Image",
        painterResource(R.drawable.tab_incident),
        textStyle = TextStyle(
            fontSize = 14.sp
        )
    )
}