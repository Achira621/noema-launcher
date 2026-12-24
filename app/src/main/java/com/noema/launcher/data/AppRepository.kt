package com.noema.launcher.data

import android.content.Context
import android.content.Intent

class AppRepository(private val context: Context) {

    fun loadLaunchableApps(categoryOverrides: Map<String, AppCategory>): List<LauncherApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPackage = context.packageName
        val resolveInfos = pm.queryIntentActivities(intent, 0)

        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPackage) return@mapNotNull null
                val label = info.loadLabel(pm).toString().trim().ifEmpty { pkg }
                val category = if (EmergencyWhitelist.isEmergency(pkg)) {
                    AppCategory.EMERGENCY
                } else {
                    categoryOverrides[pkg] ?: EmergencyWhitelist.inferDefaultCategory(pkg, label)
                }
                LauncherApp(
                    packageName = pkg,
                    label = label,
                    category = category
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }
}
