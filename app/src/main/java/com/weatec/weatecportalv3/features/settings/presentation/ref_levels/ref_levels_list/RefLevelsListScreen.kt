package com.weatec.weatecportalv3.features.settings.presentation.ref_levels.ref_levels_list


import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.FlagColor
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.settings.data.RefLevel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun RefLevelsListScreen(
    viewModel: RefLevelsListViewModel = hiltViewModel(),
    onItemClick: (RefLevel) -> Unit
) {
    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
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
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.listData.value.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.listData.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Ref Levels found",
            icon = painterResource(R.drawable.ic_flag),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.ref_levels
            ),
            leftIcon = painterResource(R.drawable.hamburger),
            onLeftClick = {
                drawerController.open()
            },
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }
            val listData = viewModel.listData.value
            items(listData) { item ->
                RefLevelCard(item) {
                    onItemClick(item)
                }
            }
            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
            if (viewModel.showLoader.value && viewModel.listData.value.isNotEmpty()) {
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
}

@Composable
private fun RefLevelCard(refLevel: RefLevel, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Ref Level",
                    text = refLevel.levelDisplayCd ?: "N/A",
                )

                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.type),
                    text = refLevel.levelCd ?: "N/A",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Start Number",
                    text = refLevel.startValue ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "End Number",
                    text = refLevel.endValue ?: "N/A",
                    maxLines = 5
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Create Incident YN",
                    text = refLevel.createIncidentYN ?: "N/A",
                )
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Flag",
                        style = MaterialTheme.typography.labelSmall
                            .copy(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                fontSize = 10.sp
                            ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.heading_text_spacer_size)))
                    Icon(
                        painter = painterResource(R.drawable.ic_flag),
                        contentDescription = "Drawer",
                        tint = FlagColor.Companion.fromString(refLevel.levelDisplayCd)?.color
                            ?: Color.Red,
                        modifier = Modifier
                            .width(15.dp)
                            .height(15.dp)

                    )
                }
            }

        }
    }
}