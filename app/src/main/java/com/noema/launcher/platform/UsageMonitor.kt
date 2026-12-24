package com.noema.launcher.platform

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings

/**
 * Optional UsageStatsManager integration for measuring real foreground time
 * spent in a launched app when checking back into NOEMA.
 * Falls back cleanly to wall-clock session duration when permission is not granted.
 */
class UsageMonitor(private val context: Context) {

    fun hasUsagePermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Returns measured foreground millis for [packageName] between [startedAtMillis]
     * and [endedAtMillis], or null if Usage Access is unavailable.
     */
    fun queryForegroundMillis(
        packageName: String,
        startedAtMillis: Long,
        endedAtMillis: Long
    ): Long? {
        if (!hasUsagePermission()) return null
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return null
        val stats = runCatching {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startedAtMillis, endedAtMillis)
        }.getOrNull() ?: return null

        val match = stats.filter { it.packageName == packageName }
        if (match.isEmpty()) return null
        return match.sumOf { it.totalTimeInForeground }.takeIf { it > 0L }
    }
}
