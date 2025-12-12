package com.weatec.weatecportalv3.features.roles.presentation.assign_permission


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.roles.data.PermissionGroup
import com.weatec.weatecportalv3.features.roles.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AssignPermissionsScreen(
    viewModel: AssignPermissionViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel,
    roleName: String,
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val listState = rememberLazyListState()

    val commonDataState by commonDataViewModel.dataState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    onBackClick()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            "MANAGE $roleName ROLE ACCESS",
            onLeftClick = {
                onBackClick()
            },
            rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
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

            val roles = commonDataState.permissionGroupsList
            items(roles) { item ->
                PermissionGroupCard(
                    item,
                    viewModel.permissions.value.firstOrNull { it.name == item.name }
                        ?: item.copy(capabilities = emptyMap())) { newPermission ->
                    viewModel.updatePermission(
                        newPermission
                    )
                }
            }

            if (roles.isNotEmpty() && PermissionsManager.canViewModule(Module.Roles.Update)) {
                item {
                    AppFilledButton(
                        text = stringResource(R.string.save),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.onSave()
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }
}

@Composable
fun PermissionGroupCard(
    permission: PermissionGroup,
    rolePermission: PermissionGroup,
    onUpdate: (PermissionGroup) -> Unit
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

            Text(
                permission.displayName ?: "",
                modifier = Modifier.padding(vertical = 2.dp),
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
            )

            val options = permission.capabilities?.keys ?: emptyList<String>()

            options.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        val checked = rolePermission.capabilities?.get(item) != null
                        AppCheckbox(
                            checked = checked,
                            onCheckedChange = { check ->
                                var capabilities = rolePermission.capabilities?.toMutableMap()
                                if (check) {
                                    capabilities?.set(
                                        item,
                                        permission.capabilities?.get(item) ?: ""
                                    )
                                } else {
                                    capabilities?.remove(item)
                                }
                                onUpdate(
                                    rolePermission.copy(
                                        capabilities = capabilities
                                    )
                                )
                            },
                            label = permission.capabilities?.get(item) ?: "",
                            labelStyle = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

        }
    }
}