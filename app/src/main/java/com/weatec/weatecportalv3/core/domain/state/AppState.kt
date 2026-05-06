package com.weatec.weatecportalv3.core.domain.state

import com.weatec.weatecportalv3.DeepLinkType
import com.weatec.weatecportalv3.core.data.api.CurrentUser
import com.weatec.weatecportalv3.features.auth.data.Permission
import com.weatec.weatecportalv3.features.settings.data.RefLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AppState {

    var refLevels: List<RefLevel>? = null
    var userToken: String = ""
    private val _currentUser = MutableStateFlow<CurrentUser?>(null)
    val currentUser: StateFlow<CurrentUser?> = _currentUser
    
    private val _incomingUrl = MutableStateFlow<String?>(null)
    val incomingUrl: StateFlow<String?> = _incomingUrl.asStateFlow()
    
    fun setIncomingUrl(url: String?) {
        _incomingUrl.value = url
    }

    private val _deepLink = MutableStateFlow<DeepLinkType>(DeepLinkType.Unknown)
    val deepLink: StateFlow<DeepLinkType> = _deepLink.asStateFlow()

    fun setDeepLink(type: DeepLinkType) {
        _deepLink.value = type
    }

    fun setCurrentUser(currentUser: CurrentUser) {
        _currentUser.value = currentUser
    }
}

object PermissionsManager {

    private val _currentUserPermissions = MutableStateFlow<List<Permission>>(emptyList())
    val permissions: StateFlow<List<Permission>> = _currentUserPermissions

    fun setCurrentUserPermissions(permissions: List<Permission>) {
        _currentUserPermissions.value = permissions
    }

    fun canViewModule(module: Module): Boolean {
        return _currentUserPermissions.value.any { it.name == module.name && it.capability == module.capability }
    }
}

sealed class Module(val name: String, val capability: String) {

    object Dashboard {
        object List : Module("dashboard", "list")
        object OpenIncidents : Module("dashboard", "open_incidents")
        object Statistics : Module("dashboard", "statistics")
        object ViewWmrcIncidentReport : Module("dashboard", "view_wmrc_incident_report")
    }

    object UnreviewedFlags {
        object List : Module("unreviewedflags", "list")
    }

    object LocalIncidents {
        object List : Module("incidents", "list")
        object View : Module("incidents", "view")
        object Save : Module("incidents", "save")
        object UpdateStatus : Module("incidents", "update_status")
        object SendMailToRecipients : Module("incidents", "send_mail_to_recipients")
        object Update : Module("incidents", "update")
        object UpdateIncidentScore : Module("incidents", "update_incident_score")
        object CombineIncidents : Module("incidents", "combine_incidents")
        object CombineSystemIncidents : Module("incidents", "combine_system_incidents")
        object CreateCommentPreset : Module("incidents", "create_comment_preset")
        object UnreviewedIncidentsRead : Module("incidents", "unreviewed_incidents_read")
        object UpdateComments : Module("incidents", "update_comments")
        object GetUnassignedIncidents : Module("incidents", "get_unassigned_incidents")
        object AddComments : Module("incidents", "add_comments")
        object ViewComments : Module("incidents", "view_comments")
        object ViewLogs : Module("incidents", "view_logs")
    }

    object MyIncidents {
        object List : Module("myincidents", "list")
        object View : Module("myincidents", "view")
        object Save : Module("myincidents", "save")
        object UpdateStatus : Module("myincidents", "update_status")
        object SendMailToRecipients : Module("myincidents", "send_mail_to_recipients")
        object Update : Module("myincidents", "update")
        object UpdateIncidentScore : Module("myincidents", "update_incident_score")
        object CombineIncidents : Module("myincidents", "combine_incidents")
        object CombineSystemIncidents : Module("myincidents", "combine_system_incidents")
        object CreateCommentPreset : Module("myincidents", "create_comment_preset")
        object UnreviewedIncidentsRead : Module("myincidents", "unreviewed_incidents_read")
        object UpdateComments : Module("myincidents", "update_comments")
        object GetUnassignedIncidents : Module("myincidents", "get_unassigned_incidents")
        object AddComments : Module("myincidents", "add_comments")
        object ViewComments : Module("myincidents", "view_comments")
        object ViewLogs : Module("myincidents", "view_logs")
    }

    object Users {
        object List : Module("users", "list")
        object View : Module("users", "view")
        object Create : Module("users", "create")
        object Update : Module("users", "update")
        object Delete : Module("users", "delete")
        object UserRelocate : Module("users", "user_relocate")
        object ViewCdl : Module("users", "view_cdl")
        object DeleteCdl : Module("users", "delete_cdl")
        object Temporarydevisionaccessreadpermission : Module("users", "temporaryDevisionAccessReadPermission")
        object Temporarydevisionaccesswritepermission : Module("users", "temporaryDevisionAccessWritePermission")
        object EmailPasswordAccess : Module("users", "email_password_access")
        object AssignRole : Module("users", "assign_role")
        object AssignCongregation : Module("users", "assign_congregation")
    }

    object Contacts {
        object List : Module("contacts", "list")
        object View : Module("contacts", "view")
        object Store : Module("contacts", "store")
        object Update : Module("contacts", "update")
        object Delete : Module("contacts", "delete")
    }

    object Devices {
        object List : Module("devices", "list")
        object View : Module("devices", "view")
        object Update : Module("devices", "update")
        object Delete : Module("devices", "delete")
        object Ignore : Module("devices", "ignore")
        object DevicesUnassignedUpdate : Module("devices", "devices_unassigned_update")
    }

    object Apps {
        object List : Module("apps", "list")
        object View : Module("apps", "view")
        object AppListOptions : Module("apps", "app_list_options")
        object CategorizeApp : Module("apps", "categorize_app")
        object Update : Module("apps", "update")
        object Delete : Module("apps", "delete")
        object AssignUserApp : Module("apps", "assign_user_app")
        object SearchForApp : Module("apps", "search_for_app")
        object AssignAppSpecificUser : Module("apps", "assign_app_specific_user")
        object AppUsageLength : Module("apps", "app_usage_length")
        object Create : Module("apps", "create")
        object AppGroupList : Module("apps", "app_group_list")
        object Edit : Module("apps", "edit")
        object GoToNextNewApp : Module("apps", "go_to_next_new_app")
    }

    object UsageRecord {
        object List : Module("usage_record", "list")
        object View : Module("usage_record", "view")
    }

    object Roles {
        object List : Module("roles", "list")
        object View : Module("roles", "view")
        object Store : Module("roles", "store")
        object Update : Module("roles", "update")
    }

    object SystemSettings {
        object List : Module("system_settings", "list")
        object View : Module("system_settings", "view")
        object Update : Module("system_settings", "update")
    }

    object RulesType {
        object List : Module("rules_type", "list")
        object View : Module("rules_type", "view")
        object Store : Module("rules_type", "store")
        object Update : Module("rules_type", "update")
        object Delete : Module("rules_type", "delete")
    }

    object Rules {
        object List : Module("rules", "list")
        object View : Module("rules", "view")
        object Store : Module("rules", "store")
        object Update : Module("rules", "update")
        object Delete : Module("rules", "delete")
        object AddComment : Module("rules", "add_comment")
        object Clone : Module("rules", "clone")
        object ExportRules : Module("rules", "export_rules")
        object ImportRules : Module("rules", "import_rules")
    }

    object Groups {
        object List : Module("groups", "list")
        object View : Module("groups", "view")
        object Create : Module("groups", "create")
        object Update : Module("groups", "update")
        object Delete : Module("groups", "delete")
    }

    object Billing {
        object BillingInfoAllRead : Module("billing", "billing_info_all_read")
        object BillingInfoAllWrite : Module("billing", "billing_info_all_write")
    }

    object RefLevels {
        object List : Module("ref_levels", "list")
        object View : Module("ref_levels", "view")
        object Update : Module("ref_levels", "update")
    }

    object RefCategoryLevels {
        object List : Module("ref_category_levels", "list")
        object View : Module("ref_category_levels", "view")
        object Update : Module("ref_category_levels", "update")
    }

    object ScoreAdjustmentReasons {
        object List : Module("score_adjustment_reasons", "list")
        object View : Module("score_adjustment_reasons", "view")
        object Store : Module("score_adjustment_reasons", "store")
        object Update : Module("score_adjustment_reasons", "update")
        object Delete : Module("score_adjustment_reasons", "delete")
    }

    object QuickScoreAdjustments {
        object List : Module("quick_score_adjustment", "list")
        object View : Module("quick_score_adjustment", "view")
        object Store : Module("quick_score_adjustment", "store")
        object Update : Module("quick_score_adjustment", "update")
        object Delete : Module("quick_score_adjustment", "delete")
    }

    object ContactTypes {
        object List : Module("contact_types", "list")
        object View : Module("contact_types", "view")
        object Update : Module("contact_types", "update")
    }

    object Categories {
        object List : Module("categories", "list")
        object View : Module("categories", "view")
        object Store : Module("categories", "store")
        object Update : Module("categories", "update")
        object Delete : Module("categories", "delete")
    }

    object HeaderQuickLinks {
        object List : Module("header_quick_links", "list")
        object View : Module("header_quick_links", "view")
        object Store : Module("header_quick_links", "store")
        object Update : Module("header_quick_links", "update")
        object Delete : Module("header_quick_links", "delete")
        object DisplayInHeader : Module("header_quick_links", "display_in_header")
    }

    object HeaderMenuItems {
        object Forum : Module("header_menu_items", "forum")
        object Staging : Module("header_menu_items", "staging")
        object Guidelines : Module("header_menu_items", "guidelines")
        object Weatec : Module("header_menu_items", "weatec")
        object Documents : Module("header_menu_items", "documents")
        object Webmail : Module("header_menu_items", "webmail")
    }

    object AdminPanel {
        object List : Module("admin_panel", "list")
    }

    object Reports {
        object List : Module("reports", "list")
        object ViewIncidentAnalysis : Module("reports", "view_incident_analysis")
        object ViewScoreChangeAnalysis : Module("reports", "view_score_change_analysis")
        object ViewInitialReviewsByCongregation : Module("reports", "view_initial_reviews_by_congregation")
        object ViewLocalReviewsByCongregation : Module("reports", "view_local_reviews_by_congregation")
        object ViewWmrcResponseTimes : Module("reports", "view_wmrc_response_times")
        object ViewUserList : Module("reports", "view_user_list")
        object ViewAlternateIncidentNotification : Module("reports", "view_alternate_incident_notification")
        object ViewIncidentsProcessedByWmrc : Module("reports", "view_incidents_processed_by_wmrc")
        object ViewIncidentsProcessedByInitialReview : Module("reports", "view_incidents_processed_by_initial_review")
        object ViewLocalIncidentsProcessedByWmrc : Module("reports", "view_local_incidents_processed_by_wmrc")
        object ViewDistrictGroupUserReport : Module("reports", "view_district_group_user_report")
        object ViewUrlsVsIncidents : Module("reports", "view_urls_vs_incidents")
        object ViewNewUserReport : Module("reports", "view_new_user_report")
        object ViewSystemReport : Module("reports", "view_system_report")
        object ViewSpecificAppUsersReport : Module("reports", "view_specific_app_users_report")
        object ViewAppListReport : Module("reports", "view_app_list_report")
        object ExportReport : Module("reports", "export_report")
        object EmailReport : Module("reports", "email_report")
    }

    object Settings {
        object List : Module("settings", "list")
    }

    object CheckApps {
        object List : Module("check_apps", "list")
    }

    object CloseMultipleIncidents {
        object List : Module("close_multiple_incidents", "list")
        object Update : Module("close_multiple_incidents", "update")
    }

    object EmailTemplates {
        object List : Module("email_templates", "list")
        object View : Module("email_templates", "view")
        object Store : Module("email_templates", "store")
        object Update : Module("email_templates", "update")
        object Delete : Module("email_templates", "delete")
        object ViewHistory : Module("email_templates", "view_history")
    }

    object SmsHistory {
        object List : Module("sms_history", "list")
        object View : Module("sms_history", "view")
        object Delete : Module("sms_history", "delete")
    }

    object InstallerSource {
        object List : Module("installer_source", "list")
        object Update : Module("installer_source", "update")
    }

    object CongregationDefaults {
        object List : Module("congregation_defaults", "list")
        object View : Module("congregation_defaults", "view")
        object UpdateGroupContacts : Module("congregation_defaults", "update_group_contacts")
        object UpdateWmrcGroup : Module("congregation_defaults", "update_wmrc_group")
    }

    object DevicesHighScoring {
        object List : Module("device_high_scoring", "list")
        object View : Module("device_high_scoring", "view")
        object Export : Module("device_high_scoring", "export")
    }

    object AppCategory {
        object List : Module("app_category", "list")
        object View : Module("app_category", "view")
        object Store : Module("app_category", "store")
        object Update : Module("app_category", "update")
        object Delete : Module("app_category", "delete")
    }

    object AppGroup {
        object List : Module("app_group", "list")
        object View : Module("app_group", "view")
        object Store : Module("app_group", "store")
        object Update : Module("app_group", "update")
    }

    object MyAccount {
        object List : Module("my_account", "list")
        object View : Module("my_account", "view")
        object Update : Module("my_account", "update")
    }

    object ScoringDashboard {
        object List : Module("scoring_dashboard", "list")
    }

    object DeviceCount {
        object List : Module("device_count_page", "list")
    }

    object UsersAssignedAppList {
        object List : Module("users_assigned_app_list", "list")
        object View : Module("users_assigned_app_list", "view")
        object Update : Module("users_assigned_app_list", "update")
        object Delete : Module("users_assigned_app_list", "delete")
    }

}