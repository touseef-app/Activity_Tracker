package com.weatec.weatecportalv3.features.installer_source.presentation


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.presentation.SearchTextField
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.apps.data.InstallerSource
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController

@Composable
fun InstallerSourceScreen(
    viewModel: InstallerSourceViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val dataState by viewModel.dataState.collectAsState()

    LaunchedEffect(Unit) {

        snapshotFlow { dataState.installerSourcesListState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> { viewModel.showLoader.value = false }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { dataState.updateInstallerSourcesState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            index?.let{
                if (index == dataState.installerSourcesList.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(
                    id = R.string.installer_source
                ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                    drawerController.open()
                }
            )
                 },
        content = { paddingValues ->

            Column(
                Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding( dimensionResource(R.dimen.padding_screens)),
            ) {
                /*Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    SearchTextField(
                        modifier = Modifier.weight(1f),
                        viewModel.searchText.value,
                        { viewModel.onSearchTextChanged(it) },
                        color = MaterialTheme.colorScheme.primary,
                        placeholder = stringResource(id = R.string.search),
                    )

                    ActionButton(
                        "Search",
                        enabled = viewModel.searchText.value.isNotEmpty()
                    ) {
//                        onSearchUserClick(viewModel.userSearchQuery.value)
//                        focusManager.clearFocus()
                        viewModel.getInstallerSourcesList(1)
                    }
                }*/
                Box(Modifier.padding(horizontal = 10.dp)) {
                    SearchTextField(
                        modifier = Modifier.fillMaxWidth(),
                        viewModel.searchText.value,
                        { viewModel.onSearchTextChanged(it) },
                        color = MaterialTheme.colorScheme.primary,
                        placeholder = stringResource(id = R.string.search),
                    )
                }
                LazyColumn(
                    Modifier.weight(1f),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {
                    item {  }

                    items(dataState.installerSourcesList){ item ->
                        InstallerSourceCard(item){ item ->
                            viewModel.updateInstallerSource(item)
                        }
                    }

                    if (viewModel.showLoader.value && dataState.installerSourcesList.isNotEmpty()) {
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
                    item {  }
//    AnimatedVisibility(
//        visible = viewModel.showAddDialog.value, enter = fadeIn(), exit = fadeOut()
//    ) {
//        AddGroupDialog(onBackClick = {
//            viewModel.showAddDialog.value = false
//        }, onCreate = {
//            viewModel.showAddDialog.value = false
//            viewModel.getGroups()
//        })
//    }

                }
            }

        }
    )

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

}

@Composable
private fun InstallerSourceCard(
    data: InstallerSource,
    onUpdateClick: (InstallerSource) -> Unit,
) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(R.dimen.padding_cards_content)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                HeadingWithText(
                    Modifier.weight(1f),
                    "Installed ID",
                    data.id.toString()
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        "Create Incident",
                        style = MaterialTheme.typography.labelSmall
                            .copy(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                fontSize = 10.sp
                            ),
                        modifier = Modifier
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.heading_text_spacer_size)))
                    AppCheckbox(
                        enabled = PermissionsManager.canViewModule(Module.InstallerSource.Update),
                        checked = data.createIncident != "N",
                        onCheckedChange = {
                            var status = ""
                            if (data.createIncident == "Y") {
                                status = "N"
                            } else {
                                status = "Y"
                            }
                            val installerSource = data.copy(createIncident = status)
                            onUpdateClick(installerSource)
                        },
                        label = "",
                        labelStyle = TextStyle(
                            fontSize = 8.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        size = 15.dp,
                    )
                }
//                Column(
//                    modifier = Modifier
//                        .weight(1f),
////                    horizontalArrangement = Arrangement.Start,
////                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Text(
//                        "Create Incident",
//                        style = TextStyle(
//                            fontSize = 12.sp,
//                            fontFamily = primaryFontFamily,
//                            fontWeight = FontWeight.Bold,
//                            color = MaterialTheme.colorScheme.onSurface
//                        ),
//                        modifier = Modifier.padding(end = 4.dp)
//                    )
//                    AppCheckbox(
//                        checked = data.createIncident != "N",
//                        onCheckedChange = {  },
//                        label = "",
//                        labelStyle = TextStyle(
//                            fontSize = 8.sp,
//                            color = MaterialTheme.colorScheme.onSurface
//                        ),
//                        size = 15.dp,
//                    )
//                }
            }

            data.packageName?.let {
                HeadingWithText(
                    Modifier,
                    "Installer Name",
                    it
                )
            }

            data.createdDate?.let {
                HeadingWithText(
                    Modifier,
                    "First Seen Date",
                    it
                )
            }

        }
    }
}

