package com.expressivetv.launcher.data

import androidx.compose.ui.graphics.ImageBitmap

enum class NavTab(val label: String) {
    HOME("Home"),
    ALL_APPS("All Apps"),
    SIDELOADED("Sideloaded"),
    SETTINGS("Settings")
}

enum class AppFilter(val label: String) {
    ALL("All"),
    TV_APPS("TV Apps"),
    SIDELOADED("Sideloaded"),
    HIDDEN("Hidden")
}

enum class SettingsSection(val label: String, val breadcrumb: String) {
    APPEARANCE("Appearance & Themes", "Settings > Appearance & Themes"),
    WALLPAPER("Wallpaper", "Settings > Wallpaper"),
    HOME_DOCK("Home & Dock", "Settings > Home & Dock"),
    ICON_STYLE("Icon Style", "Settings > Icon Style"),
    MOTION_SPEED("Motion & Speed", "Settings > Motion & Speed"),
    SYSTEM_TWEAKS("System & Tweaks", "Settings > Wallpaper & System Tweaks")
}

enum class ExpressivePaletteId(val label: String) {
    CORAL_SUNSET("Coral Sunset"),
    LAVENDER_MIST("Lavender Mist"),
    TEAL_OCEAN("Teal Ocean"),
    AMBER_GOLD("Amber Gold"),
    MINT_LEAF("Mint Leaf"),
    ROSE_BERRY("Rose Berry")
}

enum class CornerStyle(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    ROUNDED("Rounded")
}

enum class TypographyScale(val label: String, val scaleFactor: Float) {
    COMPACT("Compact", 0.90f),
    STANDARD("Standard", 1.00f),
    EXPRESSIVE_BOLD("Expressive Bold", 1.10f)
}

enum class AnimationSpeed(val label: String, val scale: Float) {
    FAST("0.5x Fast", 0.5f),
    NORMAL("1x Normal", 1.0f),
    OFF("Off", 0.0f)
}

enum class FocusScaleStrength(val label: String, val factor: Float) {
    SUBTLE("Subtle", 1.035f),
    EXPRESSIVE("Expressive", 1.065f),
    NONE("None", 1.0f)
}

enum class IconFitMode(val label: String) {
    CONTAIN("Contain"),
    FILL("Fill")
}

enum class IconPaddingMode(val label: String, val fraction: Float) {
    COMPACT("Compact", 0.08f),
    STANDARD("Standard", 0.14f),
    GENEROUS("Generous", 0.21f)
}

enum class ClockFormatMode(val label: String) {
    SYSTEM("System"),
    H12("12-Hour"),
    H24("24-Hour")
}

enum class GridColumnMode(val label: String, val columns: Int) {
    AUTO("Auto (6 TV)", 6),
    FIVE("5 Columns", 5),
    SIX("6 Columns", 6)
}

data class AppEntry(
    val packageName: String,
    val label: String,
    val isTvApp: Boolean,
    val isSideloaded: Boolean,
    val isSystemApp: Boolean,
    val canUninstall: Boolean
)

data class DynamicPaletteColors(
    val primaryArgb: Long,
    val secondaryArgb: Long,
    val backgroundArgb: Long,
    val surfaceArgb: Long,
    val surfaceContainerHighArgb: Long
)

data class LauncherSettings(
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val customOrderPackages: List<String> = emptyList(),
    val hasSeededFavorites: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val paletteId: ExpressivePaletteId = ExpressivePaletteId.CORAL_SUNSET,
    val cornerStyle: CornerStyle = CornerStyle.SQUIRCLE,
    val typographyScale: TypographyScale = TypographyScale.EXPRESSIVE_BOLD,
    val animationSpeed: AnimationSpeed = AnimationSpeed.FAST,
    val focusScaleStrength: FocusScaleStrength = FocusScaleStrength.EXPRESSIVE,
    val wallpaperPath: String? = null,
    val wallpaperLabel: String? = null,
    val dynamicPalette: DynamicPaletteColors? = null,
    val iconFitMode: IconFitMode = IconFitMode.CONTAIN,
    val iconPaddingMode: IconPaddingMode = IconPaddingMode.STANDARD,
    val monochromeIcons: Boolean = false,
    val showFavoritesLabels: Boolean = true,
    val showAppsAndToolsRow: Boolean = true,
    val showDateOnHome: Boolean = true,
    val clockFormatMode: ClockFormatMode = ClockFormatMode.SYSTEM,
    val gridColumnMode: GridColumnMode = GridColumnMode.AUTO,
    val privateDnsHostname: String = "dns.adguard-dns.com",
    val hasCompletedOnboarding: Boolean = false,
    val updateSnoozeUntilMillis: Long = 0L,
    val updateSnoozedTag: String? = null,
    val updateSnoozeMinutes: Int = 10,
    val lastUpdateCheckMillis: Long = 0L
)

data class ReleaseAssetInfo(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256Digest: String? = null
)

data class RemoteReleaseInfo(
    val tagName: String,
    val versionName: String,
    val title: String,
    val changelog: String,
    val htmlUrl: String,
    val apkAsset: ReleaseAssetInfo?
)

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState {
        val fraction: Float
            get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
    }
    data class ReadyToInstall(val apkPath: String, val versionTag: String) : UpdateDownloadState
    data class NeedsInstallPermission(val apkPath: String, val versionTag: String) : UpdateDownloadState
    data class Error(val message: String) : UpdateDownloadState
}

data class PermissionsSnapshot(
    val notificationsGranted: Boolean = false,
    val mediaGranted: Boolean = false,
    val installUnknownAppsGranted: Boolean = false,
    val usageAccessGranted: Boolean = false,
    val writeSettingsGranted: Boolean = false,
    val defaultLauncherGranted: Boolean = false,
    val writeSecureSettingsGranted: Boolean = false
) {
    val runtimeBundleGranted: Boolean
        get() = notificationsGranted && mediaGranted

    val requiredCount: Int = 6
    val grantedCount: Int
        get() = listOf(
            notificationsGranted,
            mediaGranted,
            installUnknownAppsGranted,
            usageAccessGranted,
            writeSettingsGranted,
            defaultLauncherGranted
        ).count { it }

    val allInteractiveGranted: Boolean
        get() = grantedCount == requiredCount
}

enum class OnboardingStep {
    RUNTIME_PERMISSIONS,
    INSTALL_UNKNOWN_APPS,
    USAGE_ACCESS,
    WRITE_SETTINGS,
    DEFAULT_LAUNCHER
}

data class NetworkStatus(
    val isConnected: Boolean = false,
    val isEthernet: Boolean = false,
    val isWifi: Boolean = false,
    val wifiLevel: Int = 0
)

data class BatteryStatus(
    val isPresent: Boolean = false,
    val percent: Int = 0,
    val isCharging: Boolean = false
)

data class DefaultLauncherStatus(
    val isDefault: Boolean = false,
    val currentLauncherLabel: String = "Not set",
    val currentLauncherPackage: String? = null
)

data class PrivateDnsStatus(
    val isSupported: Boolean = true,
    val isEnabled: Boolean = false,
    val mode: String = "opportunistic",
    val hostname: String = "dns.adguard-dns.com",
    val hasPermission: Boolean = false
)

data class SystemAnimationStatus(
    val hasPermission: Boolean = false,
    val animatorScale: Float? = null,
    val transitionScale: Float? = null,
    val windowScale: Float? = null
)

data class CacheStatsStatus(
    val hasUsagePermission: Boolean = false,
    val isScanning: Boolean = false,
    val totalCacheBytes: Long? = null,
    val launcherCacheBytes: Long = 0L,
    val availableRamBytes: Long = 0L,
    val totalRamBytes: Long = 0L,
    val lastFreedRamBytes: Long? = null
)

data class ContextMenuState(
    val app: AppEntry,
    val anchorX: Float = 0f,
    val anchorY: Float = 0f,
    val anchorWidth: Float = 0f,
    val anchorHeight: Float = 0f
)

data class PermissionPromptState(
    val title: String,
    val message: String,
    val commandToCopy: String? = null,
    val actionLabel: String = "Open Settings",
    val permissionType: PermissionRequestType
)

enum class PermissionRequestType {
    WRITE_SECURE_SETTINGS,
    PACKAGE_USAGE_STATS,
    STORAGE_WALLPAPER
}

data class LoadedWallpaper(
    val path: String,
    val bitmap: ImageBitmap
)
