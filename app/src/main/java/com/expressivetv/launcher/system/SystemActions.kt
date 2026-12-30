package com.expressivetv.launcher.system

import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.expressivetv.launcher.data.BatteryStatus
import com.expressivetv.launcher.data.ClockFormatMode
import com.expressivetv.launcher.data.DefaultLauncherStatus
import com.expressivetv.launcher.data.DynamicPaletteColors
import com.expressivetv.launcher.data.NetworkStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CopiedWallpaper(
    val path: String,
    val label: String,
    val previewBitmap: ImageBitmap,
    val dynamicPalette: DynamicPaletteColors
)

object SystemActions {

    private const val WALLPAPER_FILENAME = "selected_wallpaper.jpg"
    private const val MAX_WALLPAPER_WIDTH = 1920
    private const val MAX_WALLPAPER_HEIGHT = 1080

    fun launchApp(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun requestUninstall(context: Context, packageName: String): Boolean {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            putExtra(Intent.EXTRA_RETURN_RESULT, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openSystemSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openNetworkSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun openUsageAccessSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun openStorageSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun getDefaultLauncherStatus(context: Context): DefaultLauncherStatus {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val pkg = resolveInfo?.activityInfo?.packageName
        if (pkg == null || pkg == "android") {
            return DefaultLauncherStatus(
                isDefault = false,
                currentLauncherLabel = "Not selected",
                currentLauncherPackage = null
            )
        }
        val label = runCatching { resolveInfo.loadLabel(pm).toString() }.getOrDefault(pkg)
        return DefaultLauncherStatus(
            isDefault = pkg == context.packageName,
            currentLauncherLabel = label.ifBlank { pkg },
            currentLauncherPackage = pkg
        )
    }

    fun buildDefaultLauncherIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS)
        if (homeSettings.resolveActivity(context.packageManager) != null) {
            return homeSettings
        }
        val chooser = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return Intent.createChooser(chooser, "Select Default Launcher")
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun formatClock(context: Context, date: Date, mode: ClockFormatMode): String {
        val use24h = when (mode) {
            ClockFormatMode.SYSTEM -> DateFormat.is24HourFormat(context)
            ClockFormatMode.H12 -> false
            ClockFormatMode.H24 -> true
        }
        val pattern = if (use24h) "HH:mm" else "h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
    }

    fun formatDate(date: Date): String {
        return SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.0f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.1f GB", gb)
    }

    suspend fun copyAndProcessWallpaper(context: Context, uri: Uri): Result<CopiedWallpaper> =
        withContext(Dispatchers.IO) {
            runCatching {
                val label = resolveDisplayName(context, uri) ?: "Custom Wallpaper"
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                require(boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                    "Selected file is not a valid image."
                }

                val sampleSize = calculateInSampleSize(
                    boundsOpts.outWidth,
                    boundsOpts.outHeight,
                    MAX_WALLPAPER_WIDTH,
                    MAX_WALLPAPER_HEIGHT
                )
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: error("Could not decode image from storage.")

                val targetFile = File(context.filesDir, WALLPAPER_FILENAME)
                FileOutputStream(targetFile).use { out ->
                    decoded.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }

                val palette = WallpaperPaletteExtractor.extract(decoded)
                val imageBitmap = decoded.asImageBitmap()

                CopiedWallpaper(
                    path = targetFile.absolutePath,
                    label = label,
                    previewBitmap = imageBitmap,
                    dynamicPalette = palette
                )
            }
        }

    suspend fun loadSavedWallpaper(path: String?): ImageBitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        runCatching {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        }.getOrNull()
    }

    fun deleteSavedWallpaper(path: String?) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }

    fun observeNetworkStatus(context: Context): Flow<NetworkStatus> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val emitCurrent = {
            trySend(readNetworkStatus(context, cm))
        }
        emitCurrent()
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                emitCurrent()
            }

            override fun onLost(network: Network) {
                emitCurrent()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                emitCurrent()
            }
        }
        runCatching { cm.registerDefaultNetworkCallback(callback) }
        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }

    private fun readNetworkStatus(context: Context, cm: ConnectivityManager): NetworkStatus {
        val activeNetwork = cm.activeNetwork ?: return NetworkStatus(isConnected = false)
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return NetworkStatus(isConnected = false)
        val isEthernet = caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val isConnected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val wifiLevel = if (isWifi) {
            runCatching {
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                @Suppress("DEPRECATION")
                val rssi = wm.connectionInfo?.rssi ?: -100
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    wm.calculateSignalLevel(rssi).coerceIn(0, 4)
                } else {
                    @Suppress("DEPRECATION")
                    WifiManager.calculateSignalLevel(rssi, 5).coerceIn(0, 4)
                }
            }.getOrDefault(3)
        } else {
            0
        }
        return NetworkStatus(
            isConnected = isConnected || isEthernet || isWifi,
            isEthernet = isEthernet,
            isWifi = isWifi,
            wifiLevel = wifiLevel
        )
    }

    fun observeBatteryStatus(context: Context): Flow<BatteryStatus> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                val present = intent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, false)
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                trySend(BatteryStatus(isPresent = present, percent = pct, isCharging = charging))
            }
        }
        val sticky = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (sticky != null) {
            receiver.onReceive(context, sticky)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }

    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
