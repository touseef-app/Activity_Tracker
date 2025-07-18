package com.example.weatec.features.reports.presentation.reports_list_screen

import android.icu.util.TimeZone
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.utils.DropDownValidator
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.ReportFilter
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.reports.presentation.ReportsListViewModel
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun ReportsListScreen(
    viewModel: ReportsListViewModel = hiltViewModel(),
    viewIncidentReport: (GetReportRequest) -> Unit = {},
    viewScoreAdjReport: (GetReportRequest) -> Unit = {},
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val drawerController = LocalDrawerController.current
    val viewState by viewModel.reportsState.collectAsState()


    LaunchedEffect(Unit) {

        snapshotFlow { viewState.reportTypesState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> { viewModel.showLoader.value = false }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar("Reports" /*stringResource(id = R.string.unreviewed_flag)*/,
                leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                    drawerController.open()
                }, rightView = { })
        },
        content = { paddingValues ->

            LazyColumn(
//                state = listState,
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {
                    FormDropdown<ReportType?>(
                        modifier = Modifier,
                        options = viewState.reportTypesList,
                        selectedOption = viewModel.selectedReportType.value,
                        onOptionSelected = {
                            viewModel.selectedReportType.value = it
                            viewModel.updateFilter(it?.code)
                                           },
                        getLabel = { reportType -> reportType?.name ?: "" },
                        label = stringResource(R.string.report_type),
                        placeholder = "Select...",
                    )
                }

                item {
                    Text(viewModel.selectedReportType.value?.description ?: "", style = MaterialTheme.typography.bodyMedium)
                }

                item{
                    ReportFiltersView(
                        selectedReportType = viewModel.selectedReportType.value,
                        startDate = viewModel.startDate.value,
                        endDate = viewModel.endDate.value,
                        onStartDateChange = { viewModel.startDate.value = it },
                        onEndDateChange = { viewModel.endDate.value = it },

                        filter = viewState.reportFiler,
                        selectedWmrc = "",
                        wmrcList = listOf("A", "B", "C"),
                        onWmrcSelected = { },
                        onClearWmrc = { },
                        selectedCongregation = "",
                        congregationList = listOf("X", "Y", "Z"),
                        onClearCongregation = { },
                        onCongregationSelected = { },
                        selectedRole = "",
                        rolesList = listOf("ALL", "ADMIN", "DEACON", "WMRC", "USER"),
                        onClearRole = { },
                        onRoleSelected = { },
                        includeInactiveDevices = true,
                        onIncludeInactiveDevicesChange = { },
                        selectedContact = "",
                        contactsList = listOf("ABC", "DEF", "GHI"),
                        onClearSelectedContact = { },
                        onContactsSelected = { },
                        selectedMonth = "",
                        monthsList = listOf("Jan", "Feb"),
                        onClearSelectedMonth = { },
                        onMonthSelected = { },
                        selectedYear = "",
                        yearsList = listOf("2023", "2024", "2025"),
                        onClearSelectedYear = { },
                        onYearSelected = { },
                        selectedAppGroup = viewModel.selectedAppGroup.value,
                        appGroupsList = viewState.appGroupsList,
                        onClearSelectedAppGroup = { viewModel.selectedAppGroup.value = null },
                        onAppGroupSelected = { viewModel.selectedAppGroup.value = it },
                        selectedDeviceType = viewModel.selectedDeviceType.value,
                        deviceTypesList = listOf("Phones", "Other Devices", "All Devices"),
                        onClearSelectedDeviceType = { viewModel.selectedDeviceType.value = null },
                        onDeviceTypeSelected = { viewModel.selectedDeviceType.value = it },

                        getIncidentAnalysisReport = {
                            viewIncidentReport(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    export = "N"
                                )
                            )
                        },
                        viewScoreAdjReport = {
                            viewScoreAdjReport(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    export = "N"
                                )
                            )
                        },
                    )
                }

            }
            if (viewModel.showLoader.value) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {}
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }
    )

}


@Composable
fun ReportFiltersView(
    selectedReportType: ReportType?,
    startDate: String,
    endDate: String,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,

    filter: ReportFilter,
    selectedWmrc: String,
    wmrcList: List<String>,
    onWmrcSelected: (String) -> Unit,
    onClearWmrc: () -> Unit,
    selectedCongregation: String,
    congregationList: List<String>,
    onClearCongregation: () -> Unit,
    onCongregationSelected: (String) -> Unit,

    selectedRole: String,
    rolesList: List<String>,
    onClearRole: () -> Unit,
    onRoleSelected: (String) -> Unit,
    includeInactiveDevices: Boolean,
    onIncludeInactiveDevicesChange: (Boolean) -> Unit,


    selectedContact: String,
    contactsList: List<String>,
    onClearSelectedContact: () -> Unit,
    onContactsSelected: (String) -> Unit,

    selectedMonth: String,
    monthsList: List<String>,
    onClearSelectedMonth: () -> Unit,
    onMonthSelected: (String) -> Unit,

    selectedYear: String,
    yearsList: List<String>,
    onClearSelectedYear: () -> Unit,
    onYearSelected: (String) -> Unit,

    selectedAppGroup: AppGroup?,
    appGroupsList: List<AppGroup>,
    onClearSelectedAppGroup: () -> Unit,
    onAppGroupSelected: (AppGroup) -> Unit,

    selectedDeviceType: String?,
    deviceTypesList: List<String>,
    onClearSelectedDeviceType: () -> Unit,
    onDeviceTypeSelected: (String) -> Unit,

    getIncidentAnalysisReport: () -> Unit,
    viewScoreAdjReport: () -> Unit,

    ) {

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {

        if (filter == ReportFilter.DateRange ||
            filter == ReportFilter.DateRangeWithWmrcCongregation ||
            filter == ReportFilter.DateRangeWithWmrc ||
            filter == ReportFilter.DateRangeAppPackageAppGroupDeviceType ){

            DateRange(
                startDate,
                endDate = endDate,
                onStartDateChange = { onStartDateChange(it) },
                onEndDateChange = { onEndDateChange(it) }
            )

        }

        if(filter == ReportFilter.DateRangeWithWmrcCongregation || filter == ReportFilter.DateRangeWithWmrc){

            FormDropdown(
                wmrcList/*userOtherInfoState.congregationGroupsList*/,
                selectedOption = selectedWmrc,
                onOptionSelected = { onWmrcSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.wmrc),
                isLoading = false/*showCongregationGroupsLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearWmrc() },
                validator = DropDownValidator(stringResource(R.string.congregation)),
                isFormSubmit = false,
            )
        }
        if (filter == ReportFilter.DateRangeWithWmrcCongregation){
            FormDropdown(
                congregationList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedCongregation,
                onOptionSelected = { onCongregationSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.congregation),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearCongregation() },
                validator = DropDownValidator(stringResource(R.string.wmrc_group)),
                isFormSubmit = false
            )
        }

        if(filter == ReportFilter.UserTypeWithInactiveDevicesCheckbox){
            FormDropdown(
                rolesList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedRole,
                onOptionSelected = { onRoleSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.user_type),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearRole() },
                validator = DropDownValidator(stringResource(R.string.user_type)),
                isFormSubmit = false
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Include inactive devices",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.padding(end = 4.dp)
                )
                AppCheckbox(
                    checked = includeInactiveDevices,
                    onCheckedChange = { onIncludeInactiveDevicesChange(it) },
                    label = "",
                    labelStyle = TextStyle(
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    size = 15.dp,
                )
            }
        }

        if (filter == ReportFilter.ContactsWithAlternateEmailRadio){

            FormDropdown(
                contactsList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedContact,
                onOptionSelected = { onContactsSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.select_contacts_to_turn_on_incidents_report),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearSelectedContact() },
                validator = null,
                isFormSubmit = false
            )

            Text(
                "Use Alternate Email",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(end = 4.dp)
            )

        }

        if (filter == ReportFilter.CurrentUser){
            // ToDo Button -> Get Current User Report
        }

        if (filter == ReportFilter.AppList){
            // ToDo Button -> Get Current User Report
        }

        if(filter == ReportFilter.MonthAndYear){
            FormDropdown(
                monthsList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedMonth,
                onOptionSelected = { onMonthSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.month),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearSelectedMonth() },
                validator = null,
                isFormSubmit = false
            )

            FormDropdown(
                yearsList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedYear,
                onOptionSelected = { onYearSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.year),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearSelectedYear() },
                validator = null,
                isFormSubmit = false
            )
        }

        if (filter == ReportFilter.DateRangeAppPackageAppGroupDeviceType){

            FormDropdown(
                yearsList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedYear,
                onOptionSelected = { onYearSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.select_app_package),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearSelectedYear() },
                validator = null,
                isFormSubmit = false
            )

            FormDropdown(
                appGroupsList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedAppGroup,
                onOptionSelected = { onAppGroupSelected(it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.select_app_group),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearSelectedAppGroup() },
                validator = null,
                isFormSubmit = false
            )

            FormDropdown(
                deviceTypesList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedDeviceType,
                onOptionSelected = { onDeviceTypeSelected(it) },
                getLabel = { it ?: "" },
                label = stringResource(R.string.select_device_type),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = true,
                onClearDropDown = { onClearSelectedDeviceType() },
                validator = null,
                isFormSubmit = false
            )

        }

        if (filter == ReportFilter.DateRange){
            AppOutlinedFilledButton(
                text = "Submit",
            ) {
                if (selectedReportType?.code == "incidentAnalysis"){
                    getIncidentAnalysisReport()
                } else if(selectedReportType?.code == "scoreChangeAnalysis"){
                    viewScoreAdjReport()
                }
            }
        }

    }
}

@Composable
private fun DateRange(
    startDate: String,
    endDate: String,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        DatePickerTextField(
            value = startDate,
            onValueChange = { onStartDateChange(it) },
            label = stringResource(R.string.start_date) + ":",
            inputFormat = UsageRecordListFilters.DATE_FORMAT,
            displayFormat = "yyyy-MM-dd",
            timeZone = TimeZone.getTimeZone("UTC")
        )

        DatePickerTextField(
            value = endDate,
            onValueChange = { onEndDateChange(it) },
            label = stringResource(R.string.end_date) + ":",
            inputFormat = UsageRecordListFilters.DATE_FORMAT,
            displayFormat = "yyyy-MM-dd",
            timeZone = TimeZone.getTimeZone("UTC")
        )
    }
}
