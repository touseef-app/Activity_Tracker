package com.example.activitytracker.data.repository

import android.app.AppOpsManager
import android.content.Context
import android.os.Process
import com.example.activitytracker.domain.repository.PermissionRepository

class PermissionRepositoryImpl(
    private val context: Context
) : PermissionRepository {
    override fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
