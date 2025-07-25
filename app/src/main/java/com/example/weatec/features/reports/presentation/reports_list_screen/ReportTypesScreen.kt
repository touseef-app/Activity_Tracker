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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.weatec.core.data.api.User
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.AppRadioButton
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.MultiSelectDropDown
import com.example.weatec.core.utils.DropDownValidator
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.reports.data.ReportFilter
import com.example.weatec.features.reports.data.api.GetReportRequest
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun ReportsListScreen(
    viewModel: ReportsListViewModel = hiltViewModel(),
    viewIncidentReport: (GetReportRequest) -> Unit = {},
    viewScoreAdjReport: (GetReportRequest) -> Unit = {},
    viewWmrcResponseTimeReport: (GetReportRequest) -> Unit = {},
    viewUsersList: (GetReportRequest) -> Unit = {},
    viewReviewsByCongregation : (GetReportRequest) -> Unit = {},
    viewProcessedIncidents : (GetReportRequest) -> Unit = {},
    viewCurrentUserReport : (GetReportRequest) -> Unit = {},
    viewNewUserReport : (GetReportRequest) -> Unit = {},
    viewSystemReport : (GetReportRequest) -> Unit = {},
    viewAlternateIncidentReport : () -> Unit = {},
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

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.updateContactNotificationState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.SuccessWithMessage -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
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
                item{
                    Text(
                        stringResource(R.string.select_any_report_hit_submit),
                        style = MaterialTheme.typography.bodyMedium)

                }

                item {
                    FormDropdown<ReportType?>(
                        modifier = Modifier,
                        options = viewState.reportTypesList,
                        selectedOption = viewModel.selectedReportType.value,
                        onOptionSelected = {
                            viewModel.selectedReportType.value = it
                            viewModel.updateFilter(it?.code)
                            viewModel.isFormSubmitted.value = false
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
                        isFormSubmitted = viewModel.isFormSubmitted.value,
                        selectedReportType = viewModel.selectedReportType.value,
                        startDate = viewModel.startDate.value,
                        endDate = viewModel.endDate.value,
                        onStartDateChange = { viewModel.startDate.value = it },
                        onEndDateChange = { viewModel.endDate.value = it },

                        filter = viewState.reportFiler,
                        selectedWmrc = viewModel.selectedWmrcUser.value,
                        wmrcList = viewState.wmrcUsersList,
                        onWmrcSelected = { viewModel.selectedWmrcUser.value = it },
                        onClearWmrc = { viewModel.selectedWmrcUser.value = null },

                        selectedCongregation = viewModel.selectedCongregationGroup.value,
                        congregationList = viewState.congregationGroupsList,
                        onClearCongregation = { viewModel.selectedCongregationGroup.value = null },
                        onCongregationSelected = { viewModel.selectedCongregationGroup.value = it },

                        selectedRole = viewModel.selectedRole.value,
                        rolesList = listOf("ALL", "ADMIN", "DEACON", "WMRC", "USER"),
                        onClearRole = { viewModel.selectedRole.value = null },
                        onRoleSelected = { viewModel.selectedRole.value = it },
                        includeInactiveDevices = viewModel.includeInactiveDevices.value,
                        onIncludeInactiveDevicesChange = { viewModel.includeInactiveDevices.value = it },

                        isLoadingContacts = viewState.contactsState == DataState.Loading,
                        selectedContacts = viewModel.selectedContactsList,
                        contactsList = viewModel.tempContactsList,
                        onContactSelected = {
                            viewModel.selectedContactsList.add(it)
                            viewModel.updateTempContactsList()
                                            },
                        onContactRemoved = {
                            viewModel.selectedContactsList.remove(it)
                            viewModel.updateTempContactsList()
                                           },
                        useAlternateEmail = viewModel.useAlternateEmail.value,
                        onChangeAlternateEmailSelection = { viewModel.useAlternateEmail.value = it },
                        updateContactNotificationSelection = { viewModel.updateContactNotification() },

                        selectedMonth = viewModel.selectedMonth.value,
                        monthsList = viewModel.months,
                        onClearSelectedMonth = { viewModel.selectedMonth.value = null },
                        onMonthSelected = { viewModel.selectedMonth.value = it },
                        selectedYear = viewModel.selectedYear.value,
                        yearsList = viewModel.yearsList,
                        onClearSelectedYear = { viewModel.selectedYear.value = null },
                        onYearSelected = { viewModel.selectedYear.value = it },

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
                        viewWmrcResponseTimeReport = {
                            viewWmrcResponseTimeReport(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    export = "N",
                                    userId = viewModel.selectedWmrcUser.value?.userId
                                )
                            )
                        },
                        viewUsersList = {
                            viewModel.isFormSubmitted.value = true
                            if(viewModel.selectedRole.value != null){
                                viewUsersList(
                                    GetReportRequest(
                                        code = viewModel.selectedReportType.value?.code,
                                        export = "N",
                                        userType = viewModel.selectedRole.value,
                                        includeInactiveDevices = viewModel.includeInactiveDevices.value
                                    )
                                )
                            }
                        },
                        viewReviewsByCongregation = {
                            viewReviewsByCongregation(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    congregationId = viewModel.selectedCongregationGroup.value?.groupId,
                                    userId = viewModel.selectedWmrcUser.value?.userId,
                                )
                            )
                        },
                        viewProcessedIncidents = {
                            viewProcessedIncidents(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value
                                )
                            )
                        },
                        viewCurrentUserReport = {
                            viewCurrentUserReport(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                )
                            )
                        },
                        viewNewUserReport = {
                            viewModel.isFormSubmitted.value = true
                            if (viewModel.selectedMonth.value != null && viewModel.selectedYear.value !=  null){
                                viewNewUserReport(
                                    GetReportRequest(
                                        code = viewModel.selectedReportType.value?.code,
                                        export = "N",
                                        month = viewModel.selectedMonth.value?.second,
                                        year = viewModel.selectedYear.value,
                                    )
                                )
                            }
                        },
                        viewSystemReport = {
                            viewSystemReport(
                                GetReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                )
                            )
                        },
                        viewAlternateIncidentReport = {
                            viewAlternateIncidentReport()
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
    isFormSubmitted: Boolean,
    selectedReportType: ReportType?,
    startDate: String,
    endDate: String,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,

    filter: ReportFilter,
    selectedWmrc: User?,
    wmrcList: List<User>,
    onWmrcSelected: (User) -> Unit,
    onClearWmrc: () -> Unit,
    selectedCongregation: CongregationGroup?,
    congregationList: List<CongregationGroup>,
    onClearCongregation: () -> Unit,
    onCongregationSelected: (CongregationGroup) -> Unit,

    selectedRole: String?,
    rolesList: List<String>,
    onClearRole: () -> Unit,
    onRoleSelected: (String) -> Unit,
    includeInactiveDevices: Boolean,
    onIncludeInactiveDevicesChange: (Boolean) -> Unit,


    isLoadingContacts: Boolean,
    selectedContacts: List<Contact>,
    contactsList: List<Contact>,
    onContactSelected: (Contact) -> Unit,
    onContactRemoved: (Contact) -> Unit,
    useAlternateEmail: Boolean,
    onChangeAlternateEmailSelection: (Boolean) -> Unit,
    updateContactNotificationSelection: () -> Unit,

    selectedMonth: Pair<String, Int>?,
    monthsList: List<Pair<String, Int>>,
    onClearSelectedMonth: () -> Unit,
    onMonthSelected: (Pair<String, Int>) -> Unit,

    selectedYear: Int?,
    yearsList: List<Int>,
    onClearSelectedYear: () -> Unit,
    onYearSelected: (Int) -> Unit,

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
    viewWmrcResponseTimeReport: () -> Unit,
    viewUsersList: () -> Unit,
    viewReviewsByCongregation: () -> Unit,
    viewProcessedIncidents: () -> Unit,
    viewCurrentUserReport: () -> Unit,
    viewNewUserReport: () -> Unit,
    viewSystemReport: () -> Unit,
    viewAlternateIncidentReport: () -> Unit,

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
                wmrcList,
                selectedOption = selectedWmrc,
                onOptionSelected = { onWmrcSelected(it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.wmrc),
                isLoading = false,
                showClearButton = true,
                onClearDropDown = { onClearWmrc() },
                validator = DropDownValidator(stringResource(R.string.wmrc)),
                isFormSubmit = false,
            )
        }
        if (filter == ReportFilter.DateRangeWithWmrcCongregation){
            FormDropdown(
                congregationList,
                selectedOption = selectedCongregation,
                onOptionSelected = { onCongregationSelected(it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.congregation),
                isLoading = false,
                showClearButton = true,
                onClearDropDown = { onClearCongregation() },
                validator = DropDownValidator(stringResource(R.string.congregation)),
                isFormSubmit = false
            )
        }

        if(filter == ReportFilter.UserTypeWithInactiveDevicesCheckbox){
            FormDropdown(
                rolesList,
                selectedOption = selectedRole,
                onOptionSelected = { onRoleSelected(it) },
                getLabel = { it },
                label = stringResource(R.string.user_type),
                showClearButton = selectedRole != null,
                onClearDropDown = { onClearRole() },
                validator = DropDownValidator(stringResource(R.string.user_type)),
                isFormSubmit = isFormSubmitted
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

            MultiSelectDropDown<Contact>(
                isLoading = isLoadingContacts,
                minHeight = 40.dp,
                options = contactsList,
                selectedOptions = selectedContacts,
                onOptionSelected = { selectedItem ->
                    onContactSelected(selectedItem)
                },
                onOptionRemoved = { removedItem ->
                    onContactRemoved(removedItem)
                },
                modifier = Modifier.fillMaxWidth(),
                getLabel = { it.name ?: "" },
                label = "Select Contacts to turn on incidents report",
                placeholder = "Select...",
                validator = null,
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
            Row {
                AppRadioButton(
                    checked = useAlternateEmail,
                    onCheckedChange = {
                        onChangeAlternateEmailSelection(!useAlternateEmail)
                    },
                    label =  "Yes",
                    isEnabled = true
                )
                AppRadioButton(
                    checked = !useAlternateEmail,
                    onCheckedChange = {
                        onChangeAlternateEmailSelection(!useAlternateEmail)
                    },
                    label = "No",
                    isEnabled = true
                )
            }

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween) {
                AppOutlinedFilledButton(
                    text = stringResource(R.string.save),
                ) {
                    updateContactNotificationSelection()
                }

                AppOutlinedFilledButton(
                    text = stringResource(R.string.view_contacts),
                ) {
                    viewAlternateIncidentReport()
                }
            }

        }

        if (filter == ReportFilter.CurrentUser){
            AppOutlinedFilledButton(
                text = stringResource(R.string.get_current_user_report),
            ) {
                viewCurrentUserReport()
            }
        }

        if (filter == ReportFilter.AppList){
            // ToDo Button -> Get Current User Report
        }

        if(filter == ReportFilter.MonthAndYear){
            FormDropdown(
                monthsList,
                selectedOption = selectedMonth,
                onOptionSelected = { onMonthSelected(it) },
                getLabel = { it.first },
                label = stringResource(R.string.month),
                showClearButton = true,
                onClearDropDown = { onClearSelectedMonth() },
                validator = DropDownValidator(stringResource(R.string.month)),
                isFormSubmit = isFormSubmitted
            )

            FormDropdown(
                yearsList,
                selectedOption = selectedYear,
                onOptionSelected = { onYearSelected(it) },
                getLabel = { it.toString() },
                label = stringResource(R.string.year),
                showClearButton = true,
                onClearDropDown = { onClearSelectedYear() },
                validator = DropDownValidator(stringResource(R.string.year)),
                isFormSubmit = isFormSubmitted
            )
            AppOutlinedFilledButton(
                text = stringResource(R.string.get_new_user_report),
            ) {
                viewNewUserReport()
            }
        }

        if (filter == ReportFilter.DateRangeAppPackageAppGroupDeviceType){

            FormDropdown(
                yearsList,
                selectedOption = selectedYear,
                onOptionSelected = { onYearSelected(it) },
                getLabel = { it.toString() },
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

        if (
            filter == ReportFilter.DateRange ||
            filter == ReportFilter.DateRangeWithWmrc ||
            filter == ReportFilter.UserTypeWithInactiveDevicesCheckbox ||
            filter == ReportFilter.DateRangeWithWmrcCongregation ){
            AppOutlinedFilledButton(
                text = "Submit",
            ) {
                if (selectedReportType?.code == "incidentAnalysis"){
                    getIncidentAnalysisReport()
                } else if(selectedReportType?.code == "scoreChangeAnalysis"){
                    viewScoreAdjReport()
                } else if(selectedReportType?.code == "wmrcResponseTimes"){
                    viewWmrcResponseTimeReport()
                } else if(selectedReportType?.code == "userList"){
                    viewUsersList()
                } else if(selectedReportType?.code == "localReviewsByCongregation" || selectedReportType?.code == "initialReviewsByCongregation"){
                    viewReviewsByCongregation()
                } else if(selectedReportType?.code == "incidentsProcessedByWmrc" ||
                    selectedReportType?.code == "incidentsProcessedByInitialReview" ||
                    selectedReportType?.code == "localIncidentsProcessedByWmrc"){
                    viewProcessedIncidents()
                } else if(selectedReportType?.code == "systemReport"){
                    viewSystemReport()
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
