package com.example.weatec.features.apps.presentation.select_app_dialog

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.presentation.components.SelectableAppCard
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SelectAppDialog(
    viewModel: SelectAppViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onConfirm: ( List<App> ) -> Unit = {}
) {

    val context = LocalContext.current
    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        val listState = rememberLazyListState()

        LaunchedEffect(Unit) {
            viewModel.uiEvent.collectLatest { event ->
                when (event) {
                    is DefaultUiEvent.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DefaultUiEvent.Success -> {
                        viewModel.showLoader.value = false
                    }

                    is DefaultUiEvent.Error -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
        }

        LaunchedEffect(listState) {
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            }.collect { index ->
                if (index == viewModel.appsList.value.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }

        CustomElevatedCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
                .padding(
                    top = paddingTop,
                    bottom = paddingBottom.times(2.0f) + paddingTop
                ), shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = dimensionResource(R.dimen.padding_cards_content)),
//                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        stringResource(R.string.all_available_apps),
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

                AppTextField(
                    value = viewModel.appName.value,
                    onValueChange = {
                        viewModel.appName.value = it
                        if (it == ""){
                            viewModel.resetList()
                        }
                                    },
                    placeholder = stringResource(id = R.string.search_app_name),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    height = 40.dp,
                    borderColor = MaterialTheme.colorScheme.primary,
                    backgroundColor = Color.Transparent,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    ),
                    placeholderTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    ),
                    trailingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.dash_ic_search),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .size(24.dp)
                                .clickable { viewModel.resetList() }
                        )
                    },
                    keyboardAction = ImeAction.Search,
                    onActionClicked = { viewModel.resetList() }
                )

                if (viewModel.showLoader.value && viewModel.appsList.value.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                }

                AnimatedVisibility(
                    visible = (!viewModel.showLoader.value && viewModel.appsList.value.isEmpty()),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    NoContentView(
                        "No Apps found",
                        icon = painterResource(R.drawable.ic_congregation),
                        /*actionTitle = "Retry",
                        onRetry = { }*/)
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {
                    item {
                        Spacer(modifier = Modifier.padding(0.dp))
                    }

                    val apps = viewModel.appsList.value
                    items(apps) { item ->
                        SelectableAppCard(false, item) {
                            viewModel.onAppSelected(item)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.padding(5.dp))
                    }
                    if (viewModel.showLoader.value && viewModel.appsList.value.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        }
                    }
                }
            }
            Box(
                Modifier.padding(
                    start = dimensionResource(R.dimen.padding_cards_content),
                    end = dimensionResource(R.dimen.padding_cards_content),
                    bottom = dimensionResource(R.dimen.padding_cards_content),
                )
            ) {
                TonalButton(
                    text = "OK"
                ) {
                    onConfirm(viewModel.selectedApps.value)
                    onBackClick()
                }
            }
        }
    }
}
