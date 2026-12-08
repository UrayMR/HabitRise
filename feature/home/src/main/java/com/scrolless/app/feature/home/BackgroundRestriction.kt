package com.scrolless.app.feature.home

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.net.toUri
import timber.log.Timber

internal data class SettingsComponent(
    val packageName: String,
    val className: String,
)

/**
 * OEMs that provide additional autostart settings.
 *
 * Android does not expose a universal API to verify
 * whether an OEM autostart setting is enabled.
 */
internal enum class BackgroundRestrictionOem(
    val settingsComponents: List<SettingsComponent>,
) {
    Xiaomi(
        settingsComponents = listOf(
            SettingsComponent(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
            ),
            SettingsComponent(
                "com.miui.securitycenter",
                "com.miui.powercenter.PowerSettings",
            ),
        ),
    ),

    Huawei(
        settingsComponents = listOf(
            SettingsComponent(
                "com.huawei.systemmanager",
                "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
            ),
            SettingsComponent(
                "com.huawei.systemmanager",
                "com.huawei.systemmanager.optimize.process.ProtectActivity",
            ),
        ),
    ),

    Honor(
        settingsComponents = listOf(
            SettingsComponent(
                "com.hihonor.systemmanager",
                "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
            ),
        ),
    ),

    Oppo(
        settingsComponents = listOf(
            SettingsComponent(
                "com.coloros.safecenter",
                "com.coloros.safecenter.permission.startup.StartupAppListActivity",
            ),
            SettingsComponent(
                "com.coloros.safecenter",
                "com.coloros.safecenter.startupapp.StartupAppListActivity",
            ),
            SettingsComponent(
                "com.oppo.safe",
                "com.oppo.safe.permission.startup.StartupAppListActivity",
            ),
        ),
    ),

    OnePlus(
        settingsComponents = listOf(
            SettingsComponent(
                "com.oneplus.security",
                "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity",
            ),
        ),
    ),

    Vivo(
        settingsComponents = listOf(
            SettingsComponent(
                "com.vivo.permissionmanager",
                "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
            ),
            SettingsComponent(
                "com.iqoo.secure",
                "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager",
            ),
        ),
    ),

    Samsung(settingsComponents = emptyList());

    val hasAutostartManager: Boolean
        get() = settingsComponents.isNotEmpty()

    companion object {
        fun current(): BackgroundRestrictionOem? {
            val manufacturers = listOf(
                Build.MANUFACTURER,
                Build.BRAND,
            ).map { it.trim().lowercase() }

            return when {
                manufacturers.any { it in listOf("xiaomi", "redmi", "poco") } ->
                    Xiaomi

                manufacturers.any { it == "huawei" } ->
                    Huawei

                manufacturers.any { it == "honor" } ->
                    Honor

                manufacturers.any { it in listOf("oppo", "realme") } ->
                    Oppo

                manufacturers.any { it == "oneplus" } ->
                    OnePlus

                manufacturers.any { it in listOf("vivo", "iqoo") } ->
                    Vivo

                manufacturers.any { it == "samsung" } ->
                    Samsung

                else -> null
            }
        }
    }
}

/**
 * Checks whether the app is exempt from Android battery optimization.
 */
internal fun Context.isIgnoringBatteryOptimizations(): Boolean {
    val powerManager = getSystemService(PowerManager::class.java)

    return powerManager?.isIgnoringBatteryOptimizations(packageName) ?: false
}

/**
 * Checks whether this device has any remaining background setup steps.
 */
internal fun BackgroundRestrictionOem?.hasPendingBackgroundSteps(
    isIgnoringBatteryOptimizations: Boolean,
): Boolean {
    return !isIgnoringBatteryOptimizations || this?.hasAutostartManager == true
}

/**
 * Returns true when this device needs additional background setup.
 */
internal fun Context.needsBackgroundSetup(): Boolean {
    val oem = BackgroundRestrictionOem.current() ?: return false

    return oem.hasPendingBackgroundSteps(
        isIgnoringBatteryOptimizations(),
    )
}

/**
 * Opens Android's battery optimization exemption dialog.
 * Falls back to the battery optimization settings list if unavailable.
 */
@SuppressLint("BatteryLife")
internal fun Context.requestIgnoreBatteryOptimizations() {
    val candidates = listOf(
        Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            "package:$packageName".toUri(),
        ),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
    )

    if (!startFirstAvailable(candidates)) {
        openBackgroundSettings(oem = null)
    }
}

/**
 * Opens battery settings for this app or the system battery optimization screen.
 */
internal fun Context.openBatterySettings() {
    if (!isIgnoringBatteryOptimizations()) {
        requestIgnoreBatteryOptimizations()
        return
    }

    val candidates = listOf(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:$packageName".toUri(),
        ),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
    )

    if (!startFirstAvailable(candidates)) {
        Timber.w("No battery settings screen could be opened")
    }
}

/**
 * Opens the most relevant battery restriction setting.
 */
internal fun Context.fixBackgroundRestrictions() {
    openBatterySettings()
}

/**
 * Opens OEM autostart settings when available.
 * Falls back to the app details page.
 */
internal fun Context.openBackgroundSettings(
    oem: BackgroundRestrictionOem?,
) {
    val candidates = oem?.settingsComponents.orEmpty().map { component ->
        Intent().setComponent(
            ComponentName(
                component.packageName,
                component.className,
            ),
        )
    } + Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        "package:$packageName".toUri(),
    )

    if (!startFirstAvailable(candidates)) {
        Timber.w("No background settings screen could be opened")
    }
}

private fun Context.startFirstAvailable(
    candidates: List<Intent>,
): Boolean {
    val activity = findActivity()
    val launcher: Context = activity ?: this

    for (intent in candidates) {
        if (activity == null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            launcher.startActivity(intent)
            Timber.i(
                "Opened background settings: %s",
                intent.component ?: intent.action,
            )
            return true
        } catch (exception: ActivityNotFoundException) {
            Timber.d(
                exception,
                "Background settings not available: %s",
                intent.component ?: intent.action,
            )
        } catch (exception: SecurityException) {
            Timber.d(
                exception,
                "Background settings not accessible: %s",
                intent.component ?: intent.action,
            )
        }
    }

    return false
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
