package com.expressivetv.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

object AppCatalogLogic {

    fun sortWithCustomOrder(
        apps: List<AppEntry>,
        customOrderPackages: List<String>
    ): List<AppEntry> {
        if (customOrderPackages.isEmpty()) {
            return apps.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
        }
        val orderMap = customOrderPackages.withIndex().associate { it.value to it.index }
        return apps.sortedWith(
            compareBy<AppEntry> { orderMap[it.packageName] ?: Int.MAX_VALUE }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
        )
    }

    fun filterApps(
        apps: List<AppEntry>,
        filter: AppFilter,
        query: String,
        hiddenPackages: Set<String>
    ): List<AppEntry> {
        val trimmedQuery = query.trim().lowercase()
        val byFilter = when (filter) {
            AppFilter.ALL -> apps.filterNot { it.packageName in hiddenPackages }
            AppFilter.TV_APPS -> apps.filter { it.isTvApp && it.packageName !in hiddenPackages }
            AppFilter.SIDELOADED -> apps.filter {
                it.isSideloaded && !it.isTvApp && it.packageName !in hiddenPackages
            }
            AppFilter.HIDDEN -> apps.filter { it.packageName in hiddenPackages }
        }
        if (trimmedQuery.isEmpty()) return byFilter
        return byFilter.filter {
            it.label.lowercase().contains(trimmedQuery) ||
                it.packageName.lowercase().contains(trimmedQuery)
        }
    }

    fun selectSeedFavorites(apps: List<AppEntry>, maxCount: Int = 6): List<String> {
        val tvFirst = apps.filter { it.isTvApp }
        val nonTv = apps.filterNot { it.isTvApp }
        return (tvFirst + nonTv)
            .take(maxCount)
            .map { it.packageName }
    }

    fun movePackage(
        currentOrder: List<String>,
        movingPackage: String,
        delta: Int
    ): List<String> {
        val index = currentOrder.indexOf(movingPackage)
        if (index == -1) return currentOrder
        val target = (index + delta).coerceIn(0, currentOrder.lastIndex)
        if (target == index) return currentOrder
        val mutable = currentOrder.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(target, item)
        return mutable
    }

    fun swapPackages(
        currentOrder: List<String>,
        firstPackage: String,
        secondPackage: String
    ): List<String> {
        val firstIndex = currentOrder.indexOf(firstPackage)
        val secondIndex = currentOrder.indexOf(secondPackage)
        if (firstIndex == -1 || secondIndex == -1 || firstIndex == secondIndex) {
            return currentOrder
        }
        val mutable = currentOrder.toMutableList()
        mutable[firstIndex] = secondPackage
        mutable[secondIndex] = firstPackage
        return mutable
    }
}

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val ownPackage: String = context.packageName

    // Bounded cache tuned for 2GB RAM AOSP set-top boxes (~160x160 ARGB_8888 ≈ 100KB/icon).
    private val iconCache = object : LruCache<String, ImageBitmap>(64) {}

    suspend fun loadInstalledApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val tvPackages = queryPackagesForCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val standardPackages = queryPackagesForCategory(Intent.CATEGORY_LAUNCHER)
        val allPackageNames = (tvPackages + standardPackages)
            .filterNot { it == ownPackage }
            .distinct()

        allPackageNames.mapNotNull { pkgName ->
            runCatching {
                val appInfo = getApplicationInfoCompat(pkgName)
                val label = packageManager.getApplicationLabel(appInfo).toString().ifBlank { pkgName }
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                val isTv = pkgName in tvPackages
                val isStandard = pkgName in standardPackages
                AppEntry(
                    packageName = pkgName,
                    label = label,
                    isTvApp = isTv,
                    isSideloaded = isStandard && !isTv,
                    isSystemApp = isSystem,
                    canUninstall = !isSystem || isUpdatedSystem
                )
            }.getOrNull()
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }

    suspend fun loadAppIcon(packageName: String, maxSizePx: Int = 160): ImageBitmap? =
        withContext(Dispatchers.IO) {
            iconCache.get(packageName)?.let { return@withContext it }
            runCatching {
                val drawable = packageManager.getApplicationIcon(packageName)
                val bitmap = drawableToBitmap(drawable, maxSizePx)
                val imageBitmap = bitmap.asImageBitmap()
                iconCache.put(packageName, imageBitmap)
                imageBitmap
            }.getOrNull()
        }

    fun invalidateIcon(packageName: String) {
        iconCache.remove(packageName)
    }

    fun clearIconCache() {
        iconCache.evictAll()
    }

    fun observePackageChanges(): Flow<String?> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                if (pkg != null) {
                    invalidateIcon(pkg)
                }
                trySend(pkg)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    private fun queryPackagesForCategory(category: String): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
        val matches = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }
        return matches.mapNotNull { it.activityInfo?.packageName }.toSet()
    }

    private fun getApplicationInfoCompat(packageName: String): ApplicationInfo {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getApplicationInfo(
                packageName,
                PackageManager.ApplicationInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getApplicationInfo(packageName, 0)
        }
    }

    private fun drawableToBitmap(drawable: Drawable, maxSizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val source = drawable.bitmap
            val width = source.width
            val height = source.height
            if (width <= maxSizePx && height <= maxSizePx) {
                return source
            }
            val scale = minOf(maxSizePx.toFloat() / width, maxSizePx.toFloat() / height)
            return Bitmap.createScaledBitmap(
                source,
                (width * scale).toInt().coerceAtLeast(1),
                (height * scale).toInt().coerceAtLeast(1),
                true
            )
        }

        val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: maxSizePx
        val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: maxSizePx
        val scale = minOf(1f, minOf(maxSizePx.toFloat() / intrinsicW, maxSizePx.toFloat() / intrinsicH))
        val targetW = (intrinsicW * scale).toInt().coerceAtLeast(1)
        val targetH = (intrinsicH * scale).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
