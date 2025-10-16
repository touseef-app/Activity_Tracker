package com.weatec.weatecportalv3.ui

import androidx.compose.runtime.Composable
import com.weatec.weatecportalv3.ui.theme.WeatecTheme


@Composable
internal fun ThemedPreview(
    content: @Composable () -> Unit
) {
    WeatecTheme {
        content()
    }
}

