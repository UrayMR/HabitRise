package com.scrolless.app.feature.settings

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Information about an installed application that can be launched.
 */
data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable,
)

/**
 * Retrieves launchable applications installed on the device.
 */
@Singleton
class InstalledAppsProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val packageManager: PackageManager
        get() = context.packageManager

    fun getInstalledApps(): List<InstalledAppInfo> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(
            launcherIntent,
            PackageManager.MATCH_ALL,
        )
            .asSequence()
            .mapNotNull { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo
                    ?: return@mapNotNull null

                val applicationInfo = activityInfo.applicationInfo
                    ?: return@mapNotNull null

                val packageName = applicationInfo.packageName

                // Do not allow HabitRise to block itself.
                if (packageName == context.packageName) {
                    return@mapNotNull null
                }

                // Ignore applications that are not enabled.
                if (!applicationInfo.enabled) {
                    return@mapNotNull null
                }

                InstalledAppInfo(
                    packageName = packageName,
                    label = resolveInfo.loadLabel(packageManager)
                        .toString(),
                    icon = resolveInfo.loadIcon(packageManager),
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }
}
