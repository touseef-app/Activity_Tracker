package com.weatec.weatecportalv3.features.reports.data

sealed class ReportFilter {
    data object DateRange : ReportFilter()
    data object StartDateOnly : ReportFilter()
    data object DateRangeWithWmrcCongregation : ReportFilter()
    data object DateRangeWithWmrc : ReportFilter()
    data object UserTypeWithInactiveDevicesCheckbox : ReportFilter()
    data object ContactsWithAlternateEmailRadio : ReportFilter()
    data object CurrentUser : ReportFilter()
    data object AppList : ReportFilter()
    data object MonthAndYear : ReportFilter()
    data object MonthAndStatus : ReportFilter()
    data object DateRangeAppPackageAppGroupDeviceType : ReportFilter()
    data object None : ReportFilter()
}