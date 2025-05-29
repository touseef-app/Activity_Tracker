package com.example.weatec.core.presentation

import android.R.attr.fontFamily
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun NavBar(
    title: String? = null,
    background: Color = MaterialTheme.colorScheme.background,
    showDivider: Boolean = true,
    leftIcon: Painter = painterResource(R.drawable.ic_back),
    leftIconTint: Color = MaterialTheme.colorScheme.onSurface,
    onLeftClick: () -> Unit,
    rightView: (@Composable () -> Unit)? = null
) {
    val statusBarHeight = getStatusBarHeight()
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight)
                .background(background)
        )
        Column(
            modifier = Modifier
                .height(50.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .height(50.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onLeftClick,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        painter = leftIcon,
                        contentDescription = "",
                        tint = leftIconTint
                    )
                }
                if (title != null) {
                    Text(
                        title,
//                    modifier = Modifier
//                        .fillMaxWidth(),
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                if (rightView != null) {
                    rightView()
                }
            }
            if (showDivider) {
                HorizontalDivider(
//                modifier = Modifier.padding(horizontal = 14.dp),
                    color = LocalColors.current.horizontalDivider,
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            NavBar(title = "Title", onLeftClick = {})
        }
    }
}