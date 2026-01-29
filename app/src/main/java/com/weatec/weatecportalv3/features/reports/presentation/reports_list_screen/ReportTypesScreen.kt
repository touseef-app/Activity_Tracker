package com.weatec.weatecportalv3.features.reports.presentation.reports_list_screen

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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.AppRadioButton
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.MultiSelectDropDown
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.DropDownAtLeastOneRequiredValidator
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.reports.data.ReportFilter
import com.weatec.weatecportalv3.features.reports.data.api.BasicReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.DetailedReportRequest
import com.weatec.weatecportalv3.features.reports.data.api.ReportType
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun ReportsListScreen(
    viewModel: ReportsListViewModel = hiltViewModel(),
    viewIncidentReport: (BasicReportRequest) -> Unit = {},
    viewUrlsVsIncidentsReport: (BasicReportRequest) -> Unit = {},
    viewScoreAdjReport: (DetailedReportRequest) -> Unit = {},
    viewWmrcResponseTimeReport: (BasicReportRequest) -> Unit = {},
    viewUsersList: (DetailedReportRequest) -> Unit = {},
    viewReviewsByCongregation : (DetailedReportRequest) -> Unit = {},
    viewProcessedIncidents : (BasicReportRequest) -> Unit = {},
    viewCurrentUserReport : (DetailedReportRequest) -> Unit = {},
    viewNewUserReport : (DetailedReportRequest) -> Unit = {},
    viewSystemReport : (BasicReportRequest) -> Unit = {},
    viewAlternateIncidentReport : () -> Unit = {},
    viewSpecificAppUserReport : (BasicReportRequest) -> Unit = {},
    viewAppListReport : (DetailedReportRequest) -> Unit = {},
    viewWmrcAvgResponseTimeReport: (BasicReportRequest) -> Unit,
    viewCommentRequestReport: (BasicReportRequest) -> Unit,
    viewOpenIncPerWmrcReport: (BasicReportRequest) -> Unit,
    viewIncidentCountReport: (BasicReportRequest) -> Unit,
    viewDevicesHighScoringReport: (String) -> Unit,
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
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                "Reports" /*stringResource(id = R.string.unreviewed_flag)*/,
                leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                    drawerController.open()
                }, rightView = { })
        },
        content = { paddingValues ->

            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_screens)),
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

                        selectedStatus = viewModel.selectedIncidentStatus.value,
                        incidentStatusList = viewState.incidentStatusList,
                        onClearIncidentStatus = { viewModel.selectedIncidentStatus.value = null },
                        onIncidentStatusSelected = { viewModel.selectedIncidentStatus.value = it },

                        selectedApp = viewModel.selectedApp.value,
                        appsList = viewState.appsList,
                        onClearSelectedApp = { viewModel.selectedApp.value = null},
                        onAppSelected = { viewModel.selectedApp.value = it},
                        isLoadingAppsNextPage = viewState.appsListState == DataState.Loading,
                        loadAppNextPage = { viewModel.loadAppsNextPage() },

                        selectedAppGroup = viewModel.selectedAppGroup.value,
                        appGroupsList = viewState.appGroupsList,
                        onClearSelectedAppGroup = { viewModel.selectedAppGroup.value = null },
                        onAppGroupSelected = { viewModel.selectedAppGroup.value = it },
                        selectedDeviceType = viewModel.selectedDeviceType.value,
                        deviceTypesList = viewState.deviceTypesList,
                        onClearSelectedDeviceType = { viewModel.selectedDeviceType.value = null },
                        onDeviceTypeSelected = { viewModel.selectedDeviceType.value = it },

                        getIncidentAnalysisReport = {
                            viewIncidentReport(
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    export = "N"
                                )
                            )
                        },
                        viewUrlsVsIncidentsReport = {
                            viewUrlsVsIncidentsReport(
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                )
                            )
                        },
                        viewScoreAdjReport = {
                            viewScoreAdjReport(
                                DetailedReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    export = "N"
                                )
                            )
                        },
                        viewWmrcResponseTimeReport = {
                            viewWmrcResponseTimeReport(
                                BasicReportRequest(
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
                                    DetailedReportRequest(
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
                                DetailedReportRequest(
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
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    mobileView = if (viewModel.selectedReportType.value?.code == "localIncidentsProcessedByWmrc") true else null
                                )
                            )
                        },
                        viewCurrentUserReport = {
                            viewCurrentUserReport(
                                DetailedReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                )
                            )
                        },
                        viewNewUserReport = {
                            viewModel.isFormSubmitted.value = true
                            if (viewModel.selectedMonth.value != null && viewModel.selectedYear.value !=  null){
                                viewNewUserReport(
                                    DetailedReportRequest(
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
                                BasicReportRequest(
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
                        viewSpecificAppUserReport = {
                            viewSpecificAppUserReport(
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                    appGroupName = viewModel.selectedAppGroup.value?.name,
                                    appGroupId = viewModel.selectedAppGroup.value?.id,
                                    appPackageName = viewModel.selectedApp.value?.appPackageName,
                                    deviceType = viewModel.selectedDeviceType.value?.typeId,
                                )
                            )
                        },
                        viewAppListReport = {
                            viewAppListReport(
                                DetailedReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                )
                            )
                        },
                        viewWmrcAvgResponseTimeReport = {
                            viewWmrcAvgResponseTimeReport(
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                )
                            )
                        },
                        viewCommentRequestReport = {
                            viewCommentRequestReport(
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                )
                            )
                        },
                        viewOpenIncPerWmrcReport = {
                            viewOpenIncPerWmrcReport(
                                BasicReportRequest(
                                    code = viewModel.selectedReportType.value?.code,
                                    export = "N",
                                    startDate = viewModel.startDate.value,
                                    endDate = viewModel.endDate.value,
                                )
                            )
                        },
                        viewIncidentCountReport = {
                            viewModel.isFormSubmitted.value = true
                            if (viewModel.selectedMonth.value != null && viewModel.selectedIncidentStatus.value !=  null){
                                viewIncidentCountReport(
                                    BasicReportRequest(
                                        code = viewModel.selectedReportType.value?.code,
                                        export = "N",
                                        month = viewModel.selectedMonth.value?.second.toString(),
                                        status = viewModel.selectedIncidentStatus.value?.refStatusCd,
                                    )
                                )
                            }
                        },
                        viewDevicesHighScoringReport = {
                            viewModel.isFormSubmitted.value = true
                            viewDevicesHighScoringReport(viewModel.startDate.value)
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

    selectedStatus: IncidentStatus?,
    incidentStatusList: List<IncidentStatus>,
    onClearIncidentStatus: () -> Unit,
    onIncidentStatusSelected: (IncidentStatus) -> Unit,

    selectedApp: App?,
    appsList: List<App>,
    onClearSelectedApp: () -> Unit,
    onAppSelected: (App) -> Unit,
    isLoadingAppsNextPage: Boolean,
    loadAppNextPage: () -> Unit,

    selectedAppGroup: AppGroup?,
    appGroupsList: List<AppGroup>,
    onClearSelectedAppGroup: () -> Unit,
    onAppGroupSelected: (AppGroup) -> Unit,

    selectedDeviceType: DeviceType?,
    deviceTypesList: List<DeviceType>,
    onClearSelectedDeviceType: () -> Unit,
    onDeviceTypeSelected: (DeviceType) -> Unit,

    getIncidentAnalysisReport: () -> Unit,
    viewUrlsVsIncidentsReport: () -> Unit,
    viewScoreAdjReport: () -> Unit,
    viewWmrcResponseTimeReport: () -> Unit,
    viewUsersList: () -> Unit,
    viewReviewsByCongregation: () -> Unit,
    viewProcessedIncidents: () -> Unit,
    viewCurrentUserReport: () -> Unit,
    viewNewUserReport: () -> Unit,
    viewSystemReport: () -> Unit,
    viewAlternateIncidentReport: () -> Unit,
    viewSpecificAppUserReport: () -> Unit,
    viewAppListReport: () -> Unit,
    viewWmrcAvgResponseTimeReport: () -> Unit,
    viewCommentRequestReport: () -> Unit,
    viewOpenIncPerWmrcReport: () -> Unit,
    viewIncidentCountReport: () -> Unit,
    viewDevicesHighScoringReport: () -> Unit,

    ) {

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        val validateSpecificAppUserReport = remember { mutableStateOf(false) }
        // Reset the validation trigger so that related fields can re-validate
        // whenever any field value changes
        LaunchedEffect(validateSpecificAppUserReport.value) {
            if (validateSpecificAppUserReport.value) {
                validateSpecificAppUserReport.value = false
            }
        }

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
        if (filter == ReportFilter.StartDateOnly){
            DatePickerTextField(
                value = startDate,
                onValueChange = { onStartDateChange(it) },
                label = stringResource(R.string.start_date) + ":",
                inputFormat = UsageRecordListFilters.Companion.DATE_FORMAT,
                displayFormat = "yyyy-MM-dd",
                timeZone = TimeZone.getTimeZone("UTC")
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
                showClearButton = selectedWmrc != null,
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
                showClearButton = selectedCongregation != null,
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppRadioButton(
                    checked = useAlternateEmail,
                    onCheckedChange = {
                        onChangeAlternateEmailSelection(!useAlternateEmail)
                    },
                    label = "Yes",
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
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))) {
                AppOutlinedFilledButton(
                    text = stringResource(R.string.save),
                ) {
                    updateContactNotificationSelection()
                }

                AppOutlinedFilledButton(
                    text = stringResource(R.string.view_contacts),
                    modifier = Modifier.weight(1f)
                ) {
                    viewAlternateIncidentReport()
                }
            }

        }

        if (filter == ReportFilter.CurrentUser){
            AppOutlinedFilledButton(
                text = stringResource(R.string.get_current_user_report),
                modifier = Modifier.fillMaxWidth()
            ) {
                viewCurrentUserReport()
            }
        }

        if (filter == ReportFilter.AppList){
            AppOutlinedFilledButton(
                text = stringResource(R.string.get_app_list_report),
                modifier = Modifier.fillMaxWidth()
            ) {
                viewAppListReport()
            }
        }

        if(filter == ReportFilter.MonthAndYear || filter == ReportFilter.MonthAndStatus){
            FormDropdown(
                monthsList,
                selectedOption = selectedMonth,
                onOptionSelected = { onMonthSelected(it) },
                getLabel = { it.first },
                label = stringResource(R.string.month)+ "*",
                showClearButton = selectedMonth != null,
                onClearDropDown = { onClearSelectedMonth() },
                validator = DropDownValidator(stringResource(R.string.month)),
                isFormSubmit = isFormSubmitted
            )
        }
        if(filter == ReportFilter.MonthAndYear){

            FormDropdown(
                yearsList,
                selectedOption = selectedYear,
                onOptionSelected = { onYearSelected(it) },
                getLabel = { it.toString() },
                label = stringResource(R.string.year)+ "*",
                showClearButton = selectedYear != null,
                onClearDropDown = { onClearSelectedYear() },
                validator = DropDownValidator(stringResource(R.string.year)),
                isFormSubmit = isFormSubmitted
            )
            AppOutlinedFilledButton(
                text = stringResource(R.string.get_new_user_report),
                modifier = Modifier.fillMaxWidth()
            ) {
                viewNewUserReport()
            }
        }
        if (filter == ReportFilter.MonthAndStatus){
            FormDropdown(
                incidentStatusList,
                selectedOption = selectedStatus,
                onOptionSelected = { onIncidentStatusSelected(it) },
                getLabel = { it.description.toString() },
                label = stringResource(R.string.status)+ "*",
                showClearButton = selectedStatus != null,
                onClearDropDown = { onClearIncidentStatus() },
                validator = DropDownValidator(stringResource(R.string.status)),
                isFormSubmit = isFormSubmitted
            )

            AppOutlinedFilledButton(
                text = stringResource(R.string.get_incident_count_report),
                modifier = Modifier.fillMaxWidth()
            ) {
                viewIncidentCountReport()
            }
        }

        if (filter == ReportFilter.DateRangeAppPackageAppGroupDeviceType){

            FormDropdown(
                appsList,
                selectedOption = selectedApp,
                onOptionSelected = {
                    onAppSelected(it)
                    validateSpecificAppUserReport.value = true
                                   },
                getLabel = { it.appName ?: "NA" },
                label = stringResource(R.string.select_app_package),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = selectedApp != null,
                onClearDropDown = {
                    onClearSelectedApp()
                    validateSpecificAppUserReport.value = true
                                  },
                validator = DropDownAtLeastOneRequiredValidator(stringResource(R.string.app_package), selectedAppGroup, stringResource(R.string.group_name)),
                isFormSubmit = validateSpecificAppUserReport.value,
                isLoadNextPage = isLoadingAppsNextPage,
                loadNextPage = loadAppNextPage
            )

            FormDropdown(
                appGroupsList/*userOtherInfoState.wmrcGroupsList*/,
                selectedOption = selectedAppGroup,
                onOptionSelected = {
                    onAppGroupSelected(it)
                    validateSpecificAppUserReport.value = true
                                   },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.select_app_group),
                isLoading = false/*showWmrcListLoading.value*/,
                showClearButton = selectedAppGroup != null,
                onClearDropDown = {
                    onClearSelectedAppGroup()
                    validateSpecificAppUserReport.value = true
                                  },
                validator = DropDownAtLeastOneRequiredValidator(stringResource(R.string.group_name),selectedApp,stringResource(R.string.app_package)),
                isFormSubmit = validateSpecificAppUserReport.value
            )

            FormDropdown(
                deviceTypesList,
                selectedOption = selectedDeviceType,
                onOptionSelected = { onDeviceTypeSelected(it) },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.select_device_type),
                showClearButton = selectedDeviceType != null,
                onClearDropDown = { onClearSelectedDeviceType() },
                isFormSubmit = false
            )

        }

        if (
            filter == ReportFilter.DateRange ||
            filter == ReportFilter.StartDateOnly ||
            filter == ReportFilter.DateRangeWithWmrc ||
            filter == ReportFilter.UserTypeWithInactiveDevicesCheckbox ||
            filter == ReportFilter.DateRangeWithWmrcCongregation ||
            filter == ReportFilter.DateRangeAppPackageAppGroupDeviceType ){
            AppOutlinedFilledButton(
                text = "Submit",
                modifier = Modifier.fillMaxWidth()
            ) {
                when (selectedReportType?.code) {
                    "incidentAnalysis" -> getIncidentAnalysisReport()
                    "devicesHighScoring" -> viewDevicesHighScoringReport()
                    "urlsVsIncidents" -> viewUrlsVsIncidentsReport()
                    "scoreChangeAnalysis" -> viewScoreAdjReport()
                    "wmrcResponseTimes" -> viewWmrcResponseTimeReport()
                    "userList" -> viewUsersList()
                    "localReviewsByCongregation", "initialReviewsByCongregation" -> viewReviewsByCongregation()
                    "incidentsProcessedByWmrc", "incidentsProcessedByInitialReview", "localIncidentsProcessedByWmrc" -> viewProcessedIncidents()
                    "systemReport" -> viewSystemReport()
                    "specificAppUsersReport" -> {
                        validateSpecificAppUserReport.value = true
                        if (selectedAppGroup != null || selectedApp != null) {
                            viewSpecificAppUserReport()
                        }
                    }
                    "wmrcAvgResponseTime" -> viewWmrcAvgResponseTimeReport()
                    "commentRequest" -> viewCommentRequestReport()
                    "openIncidentsWMRC" -> viewOpenIncPerWmrcReport()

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
            inputFormat = UsageRecordListFilters.Companion.DATE_FORMAT,
            displayFormat = "yyyy-MM-dd",
            timeZone = TimeZone.getTimeZone("UTC")
        )

        DatePickerTextField(
            value = endDate,
            onValueChange = { onEndDateChange(it) },
            label = stringResource(R.string.end_date) + ":",
            inputFormat = UsageRecordListFilters.Companion.DATE_FORMAT,
            displayFormat = "yyyy-MM-dd",
            timeZone = TimeZone.getTimeZone("UTC")
        )
    }
}
