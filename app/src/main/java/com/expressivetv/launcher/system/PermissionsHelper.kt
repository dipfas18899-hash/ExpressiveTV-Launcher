package com.expressivetv.launcher.system

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.expressivetv.launcher.data.OnboardingStep
import com.expressivetv.launcher.data.PermissionsSnapshot

object PermissionsHelper {

    fun runtimePermissionsForDevice(): Array<String> = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
                add(Manifest.permission.READ_MEDIA_IMAGES)
                add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                add(Manifest.permission.READ_MEDIA_IMAGES)
            }
            else -> {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }.toTypedArray()

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasMediaPermission(context: Context): Boolean {
        val perms = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> listOf(
                Manifest.permission.READ_MEDIA_IMAGES
            )
            else -> listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        return perms.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun canInstallUnknownApps(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    fun canWriteSystemSettings(context: Context): Boolean {
        return Settings.System.canWrite(context)
    }

    fun snapshot(context: Context): PermissionsSnapshot {
        return PermissionsSnapshot(
            notificationsGranted = hasNotificationPermission(context),
            mediaGranted = hasMediaPermission(context),
            installUnknownAppsGranted = canInstallUnknownApps(context),
            usageAccessGranted = SystemTweaks.hasUsageStatsPermission(context),
            writeSettingsGranted = canWriteSystemSettings(context),
            defaultLauncherGranted = SystemActions.getDefaultLauncherStatus(context).isDefault,
            writeSecureSettingsGranted = SystemTweaks.hasWriteSecureSettings(context)
        )
    }

    fun missingOnboardingSteps(snapshot: PermissionsSnapshot): List<OnboardingStep> = buildList {
        if (!snapshot.runtimeBundleGranted) add(OnboardingStep.RUNTIME_PERMISSIONS)
        if (!snapshot.installUnknownAppsGranted) add(OnboardingStep.INSTALL_UNKNOWN_APPS)
        if (!snapshot.usageAccessGranted) add(OnboardingStep.USAGE_ACCESS)
        if (!snapshot.writeSettingsGranted) add(OnboardingStep.WRITE_SETTINGS)
        if (!snapshot.defaultLauncherGranted) add(OnboardingStep.DEFAULT_LAUNCHER)
    }

    fun buildUnknownSourcesIntent(context: Context): Intent {
        val pkgIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        return if (pkgIntent.resolveActivity(context.packageManager) != null) {
            pkgIntent
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun buildUsageAccessIntent(context: Context): Intent {
        val usageIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        return if (usageIntent.resolveActivity(context.packageManager) != null) {
            usageIntent
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }

    fun buildWriteSettingsIntent(context: Context): Intent {
        val writeIntent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        return if (writeIntent.resolveActivity(context.packageManager) != null) {
            writeIntent
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }
}
