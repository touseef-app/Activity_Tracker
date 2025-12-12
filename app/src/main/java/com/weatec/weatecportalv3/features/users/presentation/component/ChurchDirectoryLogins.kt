package com.weatec.weatecportalv3.features.users.presentation.component


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.features.users.data.ChurchDirectoryLogin
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun ChurchDirectoryLogins(
    viewModel: ChurchDirectoryLoginsViewModel,
    showDelete : Boolean = true
) {

    val context = LocalContext.current
    val churchDirectoryState by viewModel.churchDirectoryState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<ChurchDirectoryLogin?>(null) }

    LaunchedEffect(Unit) {

        snapshotFlow { churchDirectoryState.dataState }
            .collect { state ->
                when (state) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        viewModel.updateChurchDirectoryState()
                    }
                    else -> {}
                }
            }
    }
    LaunchedEffect(Unit) {

        snapshotFlow { churchDirectoryState.deleteChurchDirectoryLoginState }
            .collect { state ->
                when (state) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        itemToDelete = null
                        AppToast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        viewModel.updateDeleteLoginState()
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        itemToDelete = null
                        AppToast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        viewModel.updateDeleteLoginState()
                    }
                    else -> {}
                }
            }
    }

//    if (viewModel.showLoader.value) {
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(MaterialTheme.colorScheme.background),
//            contentAlignment = Alignment.Center
//        ) {
//            Loader()
//        }
//    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            items(churchDirectoryState.loginsList) { item ->
                ChurchDirectoryLoginCard(
                    info = item,
                    rightView = {
                        if (showDelete && PermissionsManager.canViewModule(Module.Users.DeleteCdl))
                            IconButton(
                                onClick = {
                                    itemToDelete = item
                                    showDialog = true
                                },
                                modifier = Modifier.size(24.dp),
                                content = {
                                    Image(
                                        painterResource(R.drawable.ic_trash),
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(20.dp),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                                    )
                                }
                            ) else null
                    })
            }

            item {}

            item {}
        }
        if (!viewModel.showLoader.value && churchDirectoryState.loginsList.isEmpty()){
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                NoContentView(
                    "No Record found",
                    icon = painterResource(R.drawable.tab_devices),
                )
            }
        }

        // Loader overlay that blocks interaction
        if (viewModel.showLoader.value) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Loader()
            }
        }
    }


    // Dialog
    if (showDialog) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showDialog = false
                itemToDelete?.let { viewModel.deleteChurchDirectoryLogin(it) }
            },
            onCancel = {
                showDialog = false
                itemToDelete = null
            }
        )
    }

}


@Composable
private fun ChurchDirectoryLoginCard(
    modifier: Modifier = Modifier,
    info: ChurchDirectoryLogin,
    rightView: (@Composable () -> Unit)? = null
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
        ) {
            IconAndTextRow(
                text = info.deviceName ?: "", icon = null, rightView = rightView,
                border = SideBorder.BOTTOM,
                textStyle = TextStyle(
                    fontSize = 14.sp
                )
            )

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "First Use Date",
                    text = info.firstUseDate ?: "",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Last Authenticated Date",
                    text = info.lastAuthDate ?: "",
                )
            }

            HeadingWithText(
                modifier = Modifier,
                headingText = "Token Expiry Date",
                text = info.lastAuthDate ?: "",
            )

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_5)))

        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        ChurchDirectoryLogins(
            hiltViewModel()
        )
    }
}