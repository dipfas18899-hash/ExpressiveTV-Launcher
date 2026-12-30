package com.expressivetv.launcher.system

import android.Manifest
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import android.provider.Settings
import com.expressivetv.launcher.data.AnimationSpeed
import com.expressivetv.launcher.data.CacheStatsStatus
import com.expressivetv.launcher.data.PrivateDnsStatus
import com.expressivetv.launcher.data.SystemAnimationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object PrivateDnsValidator {
    private val HOSTNAME_LABEL_REGEX = Regex("^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?$")

    fun isValidHostname(raw: String): Boolean {
        val candidate = raw.trim()
        if (candidate.isEmpty() || candidate.length > 253) return false
        if (candidate.contains("://") || candidate.contains("/") || candidate.contains(" ")) {
            return false
        }
        val labels = candidate.split(".")
        if (labels.size < 2) return false
        return labels.all { label -> HOSTNAME_LABEL_REGEX.matches(label) }
    }
}

object SystemTweaks {

    private const val PRIVATE_DNS_MODE_KEY = "private_dns_mode"
    private const val PRIVATE_DNS_SPECIFIER_KEY = "private_dns_specifier"
    private const val MODE_HOSTNAME = "hostname"
    private const val MODE_OPPORTUNISTIC = "opportunistic"

    fun hasWriteSecureSettings(context: Context): Boolean {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED
    }

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun adbGrantSecureSettingsCommand(packageName: String): String {
        return "adb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS"
    }

    fun readPrivateDnsStatus(context: Context, fallbackHostname: String): PrivateDnsStatus {
        val isSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        val hasPerm = hasWriteSecureSettings(context)
        if (!isSupported) {
            return PrivateDnsStatus(
                isSupported = false,
                isEnabled = false,
                mode = "unsupported",
                hostname = fallbackHostname,
                hasPermission = hasPerm
            )
        }
        val cr = context.contentResolver
        val mode = runCatching {
            Settings.Global.getString(cr, PRIVATE_DNS_MODE_KEY)
        }.getOrNull() ?: MODE_OPPORTUNISTIC
        val specifier = runCatching {
            Settings.Global.getString(cr, PRIVATE_DNS_SPECIFIER_KEY)
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallbackHostname

        return PrivateDnsStatus(
            isSupported = true,
            isEnabled = mode == MODE_HOSTNAME,
            mode = mode,
            hostname = specifier,
            hasPermission = hasPerm
        )
    }

    fun writePrivateDns(
        context: Context,
        enabled: Boolean,
        hostname: String
    ): Result<PrivateDnsStatus> = runCatching {
        require(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            "Private DNS requires Android 9.0 (API 28) or newer."
        }
        check(hasWriteSecureSettings(context)) {
            "WRITE_SECURE_SETTINGS is not granted."
        }
        val cleanHost = hostname.trim()
        if (enabled) {
            require(PrivateDnsValidator.isValidHostname(cleanHost)) {
                "Enter a valid DNS-over-TLS hostname (e.g. dns.adguard-dns.com)."
            }
            Settings.Global.putString(context.contentResolver, PRIVATE_DNS_SPECIFIER_KEY, cleanHost)
            Settings.Global.putString(context.contentResolver, PRIVATE_DNS_MODE_KEY, MODE_HOSTNAME)
        } else {
            Settings.Global.putString(
                context.contentResolver,
                PRIVATE_DNS_MODE_KEY,
                MODE_OPPORTUNISTIC
            )
        }
        readPrivateDnsStatus(context, cleanHost.ifBlank { "dns.adguard-dns.com" })
    }

    fun readSystemAnimationStatus(context: Context): SystemAnimationStatus {
        val hasPerm = hasWriteSecureSettings(context)
        val cr = context.contentResolver
        return SystemAnimationStatus(
            hasPermission = hasPerm,
            animatorScale = runCatching {
                Settings.Global.getFloat(cr, Settings.Global.ANIMATOR_DURATION_SCALE)
            }.getOrNull(),
            transitionScale = runCatching {
                Settings.Global.getFloat(cr, Settings.Global.TRANSITION_ANIMATION_SCALE)
            }.getOrNull(),
            windowScale = runCatching {
                Settings.Global.getFloat(cr, Settings.Global.WINDOW_ANIMATION_SCALE)
            }.getOrNull()
        )
    }

    fun writeSystemAnimationScale(
        context: Context,
        speed: AnimationSpeed
    ): Result<SystemAnimationStatus> = runCatching {
        check(hasWriteSecureSettings(context)) {
            "WRITE_SECURE_SETTINGS is not granted."
        }
        val cr = context.contentResolver
        val value = speed.scale
        Settings.Global.putFloat(cr, Settings.Global.ANIMATOR_DURATION_SCALE, value)
        Settings.Global.putFloat(cr, Settings.Global.TRANSITION_ANIMATION_SCALE, value)
        Settings.Global.putFloat(cr, Settings.Global.WINDOW_ANIMATION_SCALE, value)
        readSystemAnimationStatus(context)
    }

    suspend fun inspectCacheAndMemory(
        context: Context,
        packageNames: List<String>
    ): CacheStatsStatus = withContext(Dispatchers.IO) {
        val hasUsage = hasUsageStatsPermission(context)
        val launcherCache = directorySizeBytes(context.cacheDir) +
            (context.externalCacheDir?.let { directorySizeBytes(it) } ?: 0L)

        val memInfo = readMemoryInfo(context)
        val totalCacheBytes = if (hasUsage) {
            queryTotalAppCacheBytes(context, (packageNames + context.packageName).distinct())
        } else {
            null
        }

        CacheStatsStatus(
            hasUsagePermission = hasUsage,
            isScanning = false,
            totalCacheBytes = totalCacheBytes,
            launcherCacheBytes = launcherCache,
            availableRamBytes = memInfo.availMem,
            totalRamBytes = memInfo.totalMem
        )
    }

    suspend fun clearLauncherCacheAndFreeMemory(
        context: Context,
        installedPackages: List<String>
    ): CacheStatsStatus = withContext(Dispatchers.IO) {
        val beforeMem = readMemoryInfo(context).availMem
        // Clear launcher's own cache directory honestly.
        runCatching {
            context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        }

        // Request background process cleanup where permitted by Android.
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val ownPackage = context.packageName
        installedPackages.forEach { pkg ->
            if (pkg != ownPackage) {
                runCatching { activityManager.killBackgroundProcesses(pkg) }
            }
        }

        val updated = inspectCacheAndMemory(context, installedPackages)
        val freedDelta = (updated.availableRamBytes - beforeMem).coerceAtLeast(0L)
        updated.copy(lastFreedRamBytes = freedDelta)
    }

    private fun queryTotalAppCacheBytes(context: Context, packageNames: List<String>): Long {
        val statsManager = context.getSystemService(StorageStatsManager::class.java) ?: return 0L
        val userHandle = Process.myUserHandle()
        val uuid = StorageManager.UUID_DEFAULT
        var total = 0L
        packageNames.forEach { pkg ->
            runCatching {
                val stats = statsManager.queryStatsForPackage(uuid, pkg, userHandle)
                total += stats.cacheBytes
            }
        }
        return total
    }

    private fun readMemoryInfo(context: Context): ActivityManager.MemoryInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    }

    private fun directorySizeBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var sum = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) sum += file.length()
        }
        return sum
    }
}
