package com.expressivetv.launcher.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expressivetv.launcher.BuildConfig
import com.expressivetv.launcher.ExpressiveLauncherApp
import com.expressivetv.launcher.data.AnimationSpeed
import com.expressivetv.launcher.data.AppCatalogLogic
import com.expressivetv.launcher.data.AppEntry
import com.expressivetv.launcher.data.AppFilter
import com.expressivetv.launcher.data.BackupSerializer
import com.expressivetv.launcher.data.BatteryStatus
import com.expressivetv.launcher.data.CacheStatsStatus
import com.expressivetv.launcher.data.ClockFormatMode
import com.expressivetv.launcher.data.ContextMenuState
import com.expressivetv.launcher.data.CornerStyle
import com.expressivetv.launcher.data.DefaultLauncherStatus
import com.expressivetv.launcher.data.ExpressivePaletteId
import com.expressivetv.launcher.data.FocusScaleStrength
import com.expressivetv.launcher.data.GridColumnMode
import com.expressivetv.launcher.data.IconFitMode
import com.expressivetv.launcher.data.IconPaddingMode
import com.expressivetv.launcher.data.LauncherSettings
import com.expressivetv.launcher.data.NavTab
import com.expressivetv.launcher.data.NetworkStatus
import com.expressivetv.launcher.data.PermissionPromptState
import com.expressivetv.launcher.data.PermissionRequestType
import com.expressivetv.launcher.data.PermissionsSnapshot
import com.expressivetv.launcher.data.PrivateDnsStatus
import com.expressivetv.launcher.data.RemoteReleaseInfo
import com.expressivetv.launcher.data.SettingsSection
import com.expressivetv.launcher.data.SystemAnimationStatus
import com.expressivetv.launcher.data.TypographyScale
import com.expressivetv.launcher.data.UpdateDownloadState
import com.expressivetv.launcher.input.UniversalKeyMapper
import com.expressivetv.launcher.system.PermissionsHelper
import com.expressivetv.launcher.system.PrivateDnsValidator
import com.expressivetv.launcher.system.SystemActions
import com.expressivetv.launcher.system.SystemTweaks
import com.expressivetv.launcher.system.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class LauncherUiState(
    val activeTab: NavTab = NavTab.HOME,
    val activeFilter: AppFilter = AppFilter.ALL,
    val activeSettingsSection: SettingsSection = SettingsSection.APPEARANCE,
    val searchQuery: String = "",
    val focusSearchTrigger: Int = 0,
    val settingsLoaded: Boolean = false,
    val showOnboardingOverlay: Boolean = false,
    val permissionsSnapshot: PermissionsSnapshot = PermissionsSnapshot(),
    val settings: LauncherSettings = LauncherSettings(),
    val installedApps: List<AppEntry> = emptyList(),
    val orderedApps: List<AppEntry> = emptyList(),
    val favoriteApps: List<AppEntry> = emptyList(),
    val appsAndTools: List<AppEntry> = emptyList(),
    val filteredApps: List<AppEntry> = emptyList(),
    val isLoadingApps: Boolean = true,
    val wallpaperBitmap: ImageBitmap? = null,
    val networkStatus: NetworkStatus = NetworkStatus(),
    val batteryStatus: BatteryStatus = BatteryStatus(),
    val defaultLauncherStatus: DefaultLauncherStatus = DefaultLauncherStatus(),
    val privateDnsStatus: PrivateDnsStatus = PrivateDnsStatus(),
    val systemAnimationStatus: SystemAnimationStatus = SystemAnimationStatus(),
    val cacheStatsStatus: CacheStatsStatus = CacheStatsStatus(),
    val focusedAppPackage: String? = null,
    val contextMenu: ContextMenuState? = null,
    val movingPackage: String? = null,
    val permissionPrompt: PermissionPromptState? = null,
    val statusMessage: String? = null,
    val privateDnsDraft: String = "dns.adguard-dns.com",
    val availableUpdate: RemoteReleaseInfo? = null,
    val isUpdateModalVisible: Boolean = false,
    val isCheckingUpdates: Boolean = false,
    val hasCheckedForUpdates: Boolean = false,
    val updateCheckError: String? = null,
    val updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ExpressiveLauncherApp
    private val prefsRepo = app.preferencesRepository
    private val appRepo = app.appRepository

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var lastLoadedWallpaperPath: String? = null
    private var didSeedThisSession = false
    private var didInitializeDnsDraft = false
    private var didInitialUpdateCheck = false

    companion object {
        private const val AUTO_UPDATE_MIN_INTERVAL_MS = 60_000L
        private const val PERIODIC_UPDATE_INTERVAL_MS = 30L * 60_000L
        private const val SNOOZE_WATCH_INTERVAL_MS = 5_000L

        fun shouldShowUpdateModal(
            release: RemoteReleaseInfo?,
            snoozedTag: String?,
            snoozeUntilMillis: Long,
            nowMillis: Long,
            manualRequest: Boolean
        ): Boolean {
            if (release == null) return false
            if (manualRequest) return true
            if (snoozedTag == release.tagName && nowMillis < snoozeUntilMillis) {
                return false
            }
            return true
        }
    }

    init {
        observeSettings()
        observePackages()
        observeNetwork()
        observeBattery()
        refreshApps()
        refreshSystemStatuses()
        startPeriodicUpdateChecks()
        startSnoozeWatcher()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { newSettings ->
                val wallpaperChanged = newSettings.wallpaperPath != lastLoadedWallpaperPath
                if (wallpaperChanged) {
                    lastLoadedWallpaperPath = newSettings.wallpaperPath
                    val bmp = SystemActions.loadSavedWallpaper(newSettings.wallpaperPath)
                    _uiState.update { it.copy(wallpaperBitmap = bmp) }
                }

                _uiState.update { state ->
                    val dnsDraft = if (!didInitializeDnsDraft) {
                        didInitializeDnsDraft = true
                        newSettings.privateDnsHostname
                    } else {
                        state.privateDnsDraft
                    }
                    recomputeDerivedLists(
                        state.copy(
                            settingsLoaded = true,
                            settings = newSettings,
                            privateDnsDraft = dnsDraft
                        )
                    )
                }

                maybeSeedInitialFavorites(newSettings, _uiState.value.installedApps)

                if (!didInitialUpdateCheck) {
                    didInitialUpdateCheck = true
                    checkForUpdates(manual = false)
                }
            }
        }
    }

    private fun observePackages() {
        viewModelScope.launch {
            appRepo.observePackageChanges().collect {
                refreshApps()
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            SystemActions.observeNetworkStatus(app).collect { status ->
                _uiState.update { it.copy(networkStatus = status) }
            }
        }
    }

    private fun observeBattery() {
        viewModelScope.launch {
            SystemActions.observeBatteryStatus(app).collect { status ->
                _uiState.update { it.copy(batteryStatus = status) }
            }
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = appRepo.loadInstalledApps()
            _uiState.update { state ->
                recomputeDerivedLists(
                    state.copy(
                        installedApps = apps,
                        isLoadingApps = false
                    )
                )
            }
            maybeSeedInitialFavorites(_uiState.value.settings, apps)
            refreshCacheStats(apps.map { it.packageName })
        }
    }

    private fun maybeSeedInitialFavorites(settings: LauncherSettings, apps: List<AppEntry>) {
        if (didSeedThisSession || settings.hasSeededFavorites || apps.isEmpty()) return
        didSeedThisSession = true
        val seeds = AppCatalogLogic.selectSeedFavorites(apps, maxCount = 6)
        viewModelScope.launch {
            prefsRepo.updatePinnedPackages(seeds, seeded = true)
        }
    }

    fun onResumeRefresh() {
        refreshSystemStatuses()
        val state = _uiState.value
        val downloadState = state.updateDownloadState
        if (downloadState is UpdateDownloadState.NeedsInstallPermission &&
            PermissionsHelper.canInstallUnknownApps(app)
        ) {
            val file = File(downloadState.apkPath)
            if (file.exists()) {
                _uiState.update {
                    it.copy(
                        updateDownloadState = UpdateDownloadState.ReadyToInstall(
                            apkPath = file.absolutePath,
                            versionTag = downloadState.versionTag
                        )
                    )
                }
                UpdateChecker.launchApkInstaller(app, file)
            }
        }
        if (state.activeTab == NavTab.HOME && state.settings.hasCompletedOnboarding && !state.showOnboardingOverlay) {
            checkForUpdates(manual = false)
        }
    }

    fun refreshSystemStatuses() {
        val currentDnsFallback = _uiState.value.settings.privateDnsHostname
        val defaultStatus = SystemActions.getDefaultLauncherStatus(app)
        val dnsStatus = SystemTweaks.readPrivateDnsStatus(app, currentDnsFallback)
        val animStatus = SystemTweaks.readSystemAnimationStatus(app)
        val permissions = PermissionsHelper.snapshot(app)

        _uiState.update {
            it.copy(
                defaultLauncherStatus = defaultStatus,
                privateDnsStatus = dnsStatus,
                systemAnimationStatus = animStatus,
                permissionsSnapshot = permissions,
                privateDnsDraft = if (dnsStatus.isEnabled) dnsStatus.hostname else it.privateDnsDraft
            )
        }
        refreshCacheStats(_uiState.value.installedApps.map { it.packageName })
    }

    private fun refreshCacheStats(packageNames: List<String>) {
        viewModelScope.launch {
            val stats = SystemTweaks.inspectCacheAndMemory(app, packageNames)
            _uiState.update { it.copy(cacheStatsStatus = stats) }
        }
    }

    suspend fun loadIcon(packageName: String): ImageBitmap? {
        return appRepo.loadAppIcon(packageName)
    }

    private fun recomputeDerivedLists(state: LauncherUiState): LauncherUiState {
        val ordered = AppCatalogLogic.sortWithCustomOrder(
            state.installedApps,
            state.settings.customOrderPackages
        )
        val byPkg = state.installedApps.associateBy { it.packageName }
        val hidden = state.settings.hiddenPackages
        val favorites = state.settings.pinnedPackages
            .mapNotNull { byPkg[it] }
            .filterNot { it.packageName in hidden }

        val favoritePkgSet = favorites.map { it.packageName }.toSet()
        val tools = ordered
            .filterNot { it.packageName in hidden || it.packageName in favoritePkgSet }
            .ifEmpty { ordered.filterNot { it.packageName in hidden } }

        val filtered = AppCatalogLogic.filterApps(
            apps = ordered,
            filter = state.activeFilter,
            query = state.searchQuery,
            hiddenPackages = hidden
        )

        return state.copy(
            orderedApps = ordered,
            favoriteApps = favorites,
            appsAndTools = tools,
            filteredApps = filtered
        )
    }

    fun selectTab(tab: NavTab) {
        _uiState.update { state ->
            val filter = when (tab) {
                NavTab.SIDELOADED -> AppFilter.SIDELOADED
                NavTab.ALL_APPS -> AppFilter.ALL
                else -> state.activeFilter
            }
            recomputeDerivedLists(
                state.copy(
                    activeTab = tab,
                    activeFilter = filter,
                    contextMenu = null,
                    movingPackage = null
                )
            )
        }
        if (tab == NavTab.HOME && _uiState.value.settings.hasCompletedOnboarding) {
            checkForUpdates(manual = false)
        }
    }

    fun cycleTab(delta: Int) {
        val next = UniversalKeyMapper.cycleTab(_uiState.value.activeTab, delta)
        selectTab(next)
    }

    fun selectFilter(filter: AppFilter) {
        _uiState.update { state ->
            val nextTab = if (filter == AppFilter.SIDELOADED) NavTab.SIDELOADED else NavTab.ALL_APPS
            recomputeDerivedLists(
                state.copy(
                    activeTab = nextTab,
                    activeFilter = filter,
                    contextMenu = null
                )
            )
        }
    }

    fun selectSettingsSection(section: SettingsSection) {
        _uiState.update {
            it.copy(
                activeTab = NavTab.SETTINGS,
                activeSettingsSection = section,
                contextMenu = null
            )
        }
        if (section == SettingsSection.SYSTEM_TWEAKS || section == SettingsSection.MOTION_SPEED) {
            refreshSystemStatuses()
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            recomputeDerivedLists(state.copy(searchQuery = query))
        }
    }

    fun requestSearchFocus() {
        _uiState.update { state ->
            val nextTab = if (state.activeTab == NavTab.ALL_APPS || state.activeTab == NavTab.SIDELOADED) {
                state.activeTab
            } else {
                NavTab.ALL_APPS
            }
            recomputeDerivedLists(
                state.copy(
                    activeTab = nextTab,
                    contextMenu = null,
                    focusSearchTrigger = state.focusSearchTrigger + 1
                )
            )
        }
    }

    fun onAppFocused(packageName: String) {
        _uiState.update { it.copy(focusedAppPackage = packageName) }
    }

    fun openContextMenu(contextMenu: ContextMenuState) {
        if (_uiState.value.movingPackage != null) return
        _uiState.update { it.copy(contextMenu = contextMenu) }
    }

    fun openContextMenuForFocusedApp() {
        val pkg = _uiState.value.focusedAppPackage ?: return
        val appEntry = _uiState.value.installedApps.firstOrNull { it.packageName == pkg } ?: return
        openContextMenu(ContextMenuState(app = appEntry))
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenu = null) }
    }

    fun launchApp(appEntry: AppEntry) {
        if (_uiState.value.movingPackage != null) {
            finishMoveMode()
            return
        }
        val launched = SystemActions.launchApp(app, appEntry.packageName)
        if (!launched) {
            if (appEntry.packageName == "com.android.settings" ||
                appEntry.packageName == "com.android.tv.settings"
            ) {
                SystemActions.openSystemSettings(app)
            } else {
                showMessage("Unable to launch ${appEntry.label}")
            }
        }
    }

    fun togglePinFavorite(appEntry: AppEntry) {
        dismissContextMenu()
        val current = _uiState.value.settings.pinnedPackages
        val updated = if (appEntry.packageName in current) {
            showMessage("Unpinned ${appEntry.label}")
            current.filterNot { it == appEntry.packageName }
        } else {
            showMessage("Pinned ${appEntry.label} to Favorites")
            current + appEntry.packageName
        }
        viewModelScope.launch {
            prefsRepo.updatePinnedPackages(updated, seeded = true)
        }
    }

    fun toggleHideApp(appEntry: AppEntry) {
        dismissContextMenu()
        val current = _uiState.value.settings.hiddenPackages
        val updated = if (appEntry.packageName in current) {
            showMessage("Unhid ${appEntry.label}")
            current - appEntry.packageName
        } else {
            showMessage("Hidden ${appEntry.label} (find it under Hidden filter)")
            current + appEntry.packageName
        }
        viewModelScope.launch {
            prefsRepo.updateHiddenPackages(updated)
        }
    }

    fun unhideAllApps() {
        viewModelScope.launch {
            prefsRepo.updateHiddenPackages(emptySet())
            showMessage("All hidden apps restored")
        }
    }

    fun resetFavoritesToAuto() {
        val seeds = AppCatalogLogic.selectSeedFavorites(_uiState.value.installedApps, maxCount = 6)
        viewModelScope.launch {
            prefsRepo.updatePinnedPackages(seeds, seeded = true)
            showMessage("Favorites reset from installed apps")
        }
    }

    fun startMoveMode(appEntry: AppEntry) {
        dismissContextMenu()
        val orderedPkgs = _uiState.value.orderedApps.map { it.packageName }
        viewModelScope.launch {
            prefsRepo.updateCustomOrder(orderedPkgs)
        }
        _uiState.update { it.copy(movingPackage = appEntry.packageName) }
    }

    fun moveSelectedAppBy(delta: Int) {
        val moving = _uiState.value.movingPackage ?: return
        val visibleOrder = if (_uiState.value.activeTab == NavTab.HOME &&
            moving in _uiState.value.settings.pinnedPackages
        ) {
            val updated = AppCatalogLogic.movePackage(_uiState.value.settings.pinnedPackages, moving, delta)
            if (updated != _uiState.value.settings.pinnedPackages) {
                viewModelScope.launch { prefsRepo.updatePinnedPackages(updated, seeded = true) }
            }
            return
        } else {
            _uiState.value.orderedApps.map { it.packageName }
        }
        val updated = AppCatalogLogic.movePackage(visibleOrder, moving, delta)
        if (updated != visibleOrder) {
            viewModelScope.launch {
                prefsRepo.updateCustomOrder(updated)
            }
        }
    }

    fun swapMovingAppWith(targetPackage: String) {
        val moving = _uiState.value.movingPackage ?: return
        if (moving == targetPackage) {
            finishMoveMode()
            return
        }
        if (_uiState.value.activeTab == NavTab.HOME &&
            moving in _uiState.value.settings.pinnedPackages &&
            targetPackage in _uiState.value.settings.pinnedPackages
        ) {
            val updated = AppCatalogLogic.swapPackages(
                _uiState.value.settings.pinnedPackages,
                moving,
                targetPackage
            )
            viewModelScope.launch { prefsRepo.updatePinnedPackages(updated, seeded = true) }
            finishMoveMode()
            return
        }
        val currentOrder = _uiState.value.orderedApps.map { it.packageName }
        val updated = AppCatalogLogic.swapPackages(currentOrder, moving, targetPackage)
        viewModelScope.launch { prefsRepo.updateCustomOrder(updated) }
        finishMoveMode()
    }

    fun finishMoveMode() {
        if (_uiState.value.movingPackage != null) {
            _uiState.update { it.copy(movingPackage = null) }
            showMessage("Order saved")
        }
    }

    fun openAppInfo(appEntry: AppEntry) {
        dismissContextMenu()
        if (!SystemActions.openAppInfo(app, appEntry.packageName)) {
            showMessage("Unable to open App Info for ${appEntry.label}")
        }
    }

    fun uninstallApp(appEntry: AppEntry) {
        dismissContextMenu()
        if (!appEntry.canUninstall) {
            showMessage("${appEntry.label} is a system app and cannot be uninstalled")
            SystemActions.openAppInfo(app, appEntry.packageName)
            return
        }
        if (!SystemActions.requestUninstall(app, appEntry.packageName)) {
            showMessage("Unable to launch uninstaller for ${appEntry.label}")
        }
    }

    fun handleBackPressed(): Boolean {
        val state = _uiState.value
        return when {
            state.showOnboardingOverlay -> {
                closeOnboardingOverlay()
                true
            }
            state.permissionPrompt != null -> {
                dismissPermissionPrompt()
                true
            }
            state.contextMenu != null -> {
                dismissContextMenu()
                true
            }
            state.movingPackage != null -> {
                finishMoveMode()
                true
            }
            state.searchQuery.isNotEmpty() &&
                (state.activeTab == NavTab.ALL_APPS || state.activeTab == NavTab.SIDELOADED) -> {
                updateSearchQuery("")
                true
            }
            state.activeTab != NavTab.HOME -> {
                selectTab(NavTab.HOME)
                true
            }
            else -> false
        }
    }

    // --- Theme & Appearance Settings ---

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDynamicColorEnabled(enabled)
            if (enabled && _uiState.value.settings.dynamicPalette == null) {
                showMessage("Pick a wallpaper image to extract dynamic colors")
            }
        }
    }

    fun selectPalette(paletteId: ExpressivePaletteId) {
        viewModelScope.launch {
            prefsRepo.setDynamicColorEnabled(false)
            prefsRepo.setPalette(paletteId)
        }
    }

    fun setCornerStyle(style: CornerStyle) {
        viewModelScope.launch { prefsRepo.setCornerStyle(style) }
    }

    fun setTypographyScale(scale: TypographyScale) {
        viewModelScope.launch { prefsRepo.setTypographyScale(scale) }
    }

    // --- Home, Dock & Icon Settings ---

    fun setShowFavoritesLabels(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowFavoritesLabels(show) }
    }

    fun setShowAppsAndToolsRow(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowAppsAndToolsRow(show) }
    }

    fun setShowDateOnHome(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowDateOnHome(show) }
    }

    fun setClockFormatMode(mode: ClockFormatMode) {
        viewModelScope.launch { prefsRepo.setClockFormatMode(mode) }
    }

    fun setGridColumnMode(mode: GridColumnMode) {
        viewModelScope.launch { prefsRepo.setGridColumnMode(mode) }
    }

    fun setIconFitMode(mode: IconFitMode) {
        viewModelScope.launch { prefsRepo.setIconFitMode(mode) }
    }

    fun setIconPaddingMode(mode: IconPaddingMode) {
        viewModelScope.launch { prefsRepo.setIconPaddingMode(mode) }
    }

    fun setMonochromeIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMonochromeIcons(enabled) }
    }

    // --- Motion & System Tweaks ---

    fun setAnimationSpeed(speed: AnimationSpeed) {
        viewModelScope.launch {
            prefsRepo.setAnimationSpeed(speed)
            val result = SystemTweaks.writeSystemAnimationScale(app, speed)
            if (result.isSuccess) {
                _uiState.update { it.copy(systemAnimationStatus = result.getOrThrow()) }
                showMessage("Animation speed set to ${speed.label} (in-app & system)")
            } else {
                showMessage("Applied ${speed.label} in-app (grant WRITE_SECURE_SETTINGS for system scale)")
                if (!SystemTweaks.hasWriteSecureSettings(app)) {
                    showWriteSecureSettingsPrompt(
                        reason = "To apply system-wide window, transition, and animator duration scales across Android TV, grant WRITE_SECURE_SETTINGS once via ADB."
                    )
                }
            }
        }
    }

    fun setFocusScaleStrength(strength: FocusScaleStrength) {
        viewModelScope.launch { prefsRepo.setFocusScaleStrength(strength) }
    }

    fun updatePrivateDnsDraft(hostname: String) {
        _uiState.update { it.copy(privateDnsDraft = hostname) }
    }

    fun togglePrivateDns(enable: Boolean) {
        val hostname = _uiState.value.privateDnsDraft.trim().ifBlank { "dns.adguard-dns.com" }
        if (enable && !PrivateDnsValidator.isValidHostname(hostname)) {
            showMessage("Enter a valid hostname like dns.adguard-dns.com")
            return
        }
        viewModelScope.launch {
            prefsRepo.setPrivateDnsHostname(hostname)
        }
        val result = SystemTweaks.writePrivateDns(app, enable, hostname)
        if (result.isSuccess) {
            _uiState.update { it.copy(privateDnsStatus = result.getOrThrow()) }
            showMessage(
                if (enable) "Private DNS enabled: $hostname" else "Private DNS disabled"
            )
        } else {
            val status = SystemTweaks.readPrivateDnsStatus(app, hostname)
            _uiState.update { it.copy(privateDnsStatus = status) }
            if (!status.isSupported) {
                showMessage("Private DNS requires Android 9.0 (API 28) or higher")
            } else if (!status.hasPermission) {
                showWriteSecureSettingsPrompt(
                    reason = "Android protects Private DNS (Settings.Global). Grant WRITE_SECURE_SETTINGS once over ADB to toggle AdGuard or custom DoT DNS directly from this launcher."
                )
            } else {
                showMessage(result.exceptionOrNull()?.message ?: "Failed to update Private DNS")
            }
        }
    }

    fun savePrivateDnsHostname() {
        val host = _uiState.value.privateDnsDraft.trim()
        if (!PrivateDnsValidator.isValidHostname(host)) {
            showMessage("Enter a valid hostname like dns.adguard-dns.com")
            return
        }
        viewModelScope.launch { prefsRepo.setPrivateDnsHostname(host) }
        if (_uiState.value.privateDnsStatus.isEnabled && SystemTweaks.hasWriteSecureSettings(app)) {
            togglePrivateDns(true)
        } else {
            showMessage("Saved DNS hostname: $host")
        }
    }

    fun onClearCacheClicked() {
        val stats = _uiState.value.cacheStatsStatus
        if (!stats.hasUsagePermission) {
            _uiState.update {
                it.copy(
                    permissionPrompt = PermissionPromptState(
                        title = "Usage Access Needed",
                        message = "To read real app cache sizes via StorageStatsManager, allow Usage Access for ExpressiveTV in Android settings. You can still clear launcher cache and free background RAM now.",
                        actionLabel = "Open Usage Access",
                        permissionType = PermissionRequestType.PACKAGE_USAGE_STATS
                    )
                )
            }
            return
        }
        runCacheAndMemoryCleanup()
    }

    fun runCacheAndMemoryCleanup() {
        viewModelScope.launch {
            _uiState.update { it.copy(cacheStatsStatus = it.cacheStatsStatus.copy(isScanning = true)) }
            val pkgs = _uiState.value.installedApps.map { it.packageName }
            val beforeLauncher = _uiState.value.cacheStatsStatus.launcherCacheBytes
            val updated = SystemTweaks.clearLauncherCacheAndFreeMemory(app, pkgs)
            _uiState.update { it.copy(cacheStatsStatus = updated) }
            val clearedLauncher = (beforeLauncher - updated.launcherCacheBytes).coerceAtLeast(0L)
            val freedRam = updated.lastFreedRamBytes ?: 0L
            showMessage(
                "Cleared ${SystemActions.formatBytes(clearedLauncher)} launcher cache • Freed ${SystemActions.formatBytes(freedRam)} RAM"
            )
        }
    }

    fun showStoragePermissionPrompt() {
        _uiState.update {
            it.copy(
                permissionPrompt = PermissionPromptState(
                    title = "Storage Access for Wallpaper",
                    message = "Grant photo/storage permission to browse local wallpapers, or continue using Android's Document Picker directly.",
                    actionLabel = "Open App Settings",
                    permissionType = PermissionRequestType.STORAGE_WALLPAPER
                )
            )
        }
    }

    private fun showWriteSecureSettingsPrompt(reason: String) {
        _uiState.update {
            it.copy(
                permissionPrompt = PermissionPromptState(
                    title = "Grant WRITE_SECURE_SETTINGS",
                    message = reason,
                    commandToCopy = SystemTweaks.adbGrantSecureSettingsCommand(app.packageName),
                    actionLabel = "Open System Settings",
                    permissionType = PermissionRequestType.WRITE_SECURE_SETTINGS
                )
            )
        }
    }

    fun dismissPermissionPrompt() {
        _uiState.update { it.copy(permissionPrompt = null) }
    }

    fun onPermissionPromptAction(type: PermissionRequestType) {
        dismissPermissionPrompt()
        when (type) {
            PermissionRequestType.WRITE_SECURE_SETTINGS -> SystemActions.openNetworkSettings(app)
            PermissionRequestType.PACKAGE_USAGE_STATS -> SystemActions.openUsageAccessSettings(app)
            PermissionRequestType.STORAGE_WALLPAPER -> SystemActions.openAppInfo(app, app.packageName)
        }
    }

    fun copyCommand(command: String) {
        SystemActions.copyToClipboard(app, "ADB Permission Command", command)
        showMessage("Copied ADB command to clipboard")
    }

    // --- Wallpaper ---

    fun applyWallpaperUri(uri: Uri) {
        viewModelScope.launch {
            val result = SystemActions.copyAndProcessWallpaper(app, uri)
            result.onSuccess { copied ->
                lastLoadedWallpaperPath = copied.path
                prefsRepo.setWallpaper(
                    path = copied.path,
                    label = copied.label,
                    dynamicColors = copied.dynamicPalette
                )
                _uiState.update { it.copy(wallpaperBitmap = copied.previewBitmap) }
                showMessage("Wallpaper updated: ${copied.label}")
            }.onFailure { err ->
                showMessage(err.message ?: "Failed to load wallpaper")
            }
        }
    }

    fun clearWallpaper() {
        viewModelScope.launch {
            SystemActions.deleteSavedWallpaper(_uiState.value.settings.wallpaperPath)
            lastLoadedWallpaperPath = null
            prefsRepo.setWallpaper(path = null, label = null, dynamicColors = null)
            prefsRepo.setDynamicColorEnabled(false)
            _uiState.update { it.copy(wallpaperBitmap = null) }
            showMessage("Reset to solid theme background")
        }
    }

    // --- Backup & Restore via SAF ---

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = BackupSerializer.exportToJson(_uiState.value.settings)
                    app.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open destination file.")
                }
            }
            if (result.isSuccess) {
                showMessage("Settings exported to JSON backup")
            } else {
                showMessage(result.exceptionOrNull()?.message ?: "Export failed")
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = app.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Could not read selected file.")
                    BackupSerializer.importFromJson(text, _uiState.value.settings).getOrThrow()
                }
            }
            result.onSuccess { imported ->
                prefsRepo.applyImportedSettings(imported)
                _uiState.update { it.copy(privateDnsDraft = imported.privateDnsHostname) }
                showMessage("Settings restored from backup")
            }.onFailure { err ->
                showMessage(err.message ?: "Invalid backup file")
            }
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun openStorageSettingsFallback() {
        SystemActions.openStorageSettings(app)
    }

    fun openSystemSettingsApp() {
        SystemActions.openSystemSettings(app)
    }

    fun openNetworkSettingsApp() {
        SystemActions.openNetworkSettings(app)
    }

    fun isPrivateDnsToggleChecked(): Boolean {
        return _uiState.value.privateDnsStatus.isEnabled
    }

    // --- Permissions Onboarding ---

    fun openPermissionsChecklist() {
        refreshSystemStatuses()
        _uiState.update { it.copy(showOnboardingOverlay = true) }
    }

    fun closeOnboardingOverlay() {
        _uiState.update { it.copy(showOnboardingOverlay = false) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
        }
        _uiState.update { it.copy(showOnboardingOverlay = false) }
        checkForUpdates(manual = false)
    }

    // --- In-App Updates & Snooze Timer ---

    private fun startPeriodicUpdateChecks() {
        viewModelScope.launch {
            while (true) {
                delay(PERIODIC_UPDATE_INTERVAL_MS)
                checkForUpdates(manual = false)
            }
        }
    }

    private fun startSnoozeWatcher() {
        viewModelScope.launch {
            while (true) {
                delay(SNOOZE_WATCH_INTERVAL_MS)
                val state = _uiState.value
                val release = state.availableUpdate ?: continue
                if (state.isUpdateModalVisible) continue
                if (!state.settings.hasCompletedOnboarding || state.showOnboardingOverlay) continue
                if (state.activeTab != NavTab.HOME) continue
                val shouldShow = shouldShowUpdateModal(
                    release = release,
                    snoozedTag = state.settings.updateSnoozedTag,
                    snoozeUntilMillis = state.settings.updateSnoozeUntilMillis,
                    nowMillis = System.currentTimeMillis(),
                    manualRequest = false
                )
                if (shouldShow) {
                    _uiState.update { it.copy(isUpdateModalVisible = true) }
                }
            }
        }
    }

    fun checkForUpdates(manual: Boolean) {
        val state = _uiState.value
        if (state.isCheckingUpdates) return
        val now = System.currentTimeMillis()
        if (!manual && (now - state.settings.lastUpdateCheckMillis) < AUTO_UPDATE_MIN_INTERVAL_MS) {
            // Re-evaluate snooze expiry against cached release even if HTTP check is throttled.
            val cached = state.availableUpdate
            if (cached != null &&
                state.settings.hasCompletedOnboarding &&
                !state.showOnboardingOverlay &&
                shouldShowUpdateModal(
                    release = cached,
                    snoozedTag = state.settings.updateSnoozedTag,
                    snoozeUntilMillis = state.settings.updateSnoozeUntilMillis,
                    nowMillis = now,
                    manualRequest = false
                )
            ) {
                _uiState.update { it.copy(isUpdateModalVisible = true) }
            }
            return
        }

        _uiState.update { it.copy(isCheckingUpdates = true, updateCheckError = null) }
        viewModelScope.launch {
            prefsRepo.setLastUpdateCheckMillis(now)
            val result = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
            _uiState.update { it.copy(isCheckingUpdates = false) }
            result.onSuccess { release ->
                if (release == null) {
                    _uiState.update {
                        it.copy(
                            hasCheckedForUpdates = true,
                            updateCheckError = null,
                            availableUpdate = null,
                            isUpdateModalVisible = false,
                            updateDownloadState = UpdateDownloadState.Idle
                        )
                    }
                    if (manual) {
                        showMessage("You're up to date (v${BuildConfig.VERSION_NAME})")
                    }
                } else {
                    if (manual) {
                        prefsRepo.clearUpdateSnooze()
                    }
                    val currentSettings = _uiState.value.settings
                    val showNow = if (manual) {
                        true
                    } else {
                        shouldShowUpdateModal(
                            release = release,
                            snoozedTag = currentSettings.updateSnoozedTag,
                            snoozeUntilMillis = currentSettings.updateSnoozeUntilMillis,
                            nowMillis = System.currentTimeMillis(),
                            manualRequest = false
                        ) && currentSettings.hasCompletedOnboarding && !_uiState.value.showOnboardingOverlay
                    }
                    _uiState.update {
                        it.copy(
                            hasCheckedForUpdates = true,
                            updateCheckError = null,
                            availableUpdate = release,
                            isUpdateModalVisible = showNow || it.isUpdateModalVisible
                        )
                    }
                }
            }.onFailure { err ->
                val errorText = err.message ?: "Could not reach GitHub Releases"
                _uiState.update {
                    it.copy(
                        hasCheckedForUpdates = true,
                        updateCheckError = errorText
                    )
                }
                if (manual) {
                    showMessage(errorText)
                }
            }
        }
    }

    fun selectUpdateSnoozeMinutes(minutes: Int) {
        val clean = if (minutes == 30) 30 else 10
        viewModelScope.launch {
            prefsRepo.setUpdateSnoozeMinutes(clean)
        }
    }

    fun snoozeUpdate(minutes: Int) {
        val release = _uiState.value.availableUpdate ?: run {
            _uiState.update { it.copy(isUpdateModalVisible = false) }
            return
        }
        val cleanMinutes = if (minutes == 30) 30 else 10
        val untilMillis = System.currentTimeMillis() + cleanMinutes * 60_000L
        viewModelScope.launch {
            prefsRepo.setUpdateSnooze(release.tagName, untilMillis, cleanMinutes)
        }
        _uiState.update { it.copy(isUpdateModalVisible = false) }
        showMessage("Update reminder snoozed for $cleanMinutes min")
    }

    fun startUpdateDownload() {
        val release = _uiState.value.availableUpdate ?: return
        if (_uiState.value.updateDownloadState is UpdateDownloadState.Downloading) return

        _uiState.update {
            it.copy(updateDownloadState = UpdateDownloadState.Downloading(0L, release.apkAsset?.sizeBytes ?: 0L))
        }
        viewModelScope.launch {
            val result = UpdateChecker.downloadApk(
                context = app,
                release = release,
                currentVersion = BuildConfig.VERSION_NAME
            ) { downloaded, total ->
                _uiState.update {
                    it.copy(updateDownloadState = UpdateDownloadState.Downloading(downloaded, total))
                }
            }

            result.onSuccess { apkFile ->
                if (PermissionsHelper.canInstallUnknownApps(app)) {
                    _uiState.update {
                        it.copy(
                            updateDownloadState = UpdateDownloadState.ReadyToInstall(
                                apkPath = apkFile.absolutePath,
                                versionTag = release.tagName
                            )
                        )
                    }
                    val launched = UpdateChecker.launchApkInstaller(app, apkFile)
                    if (!launched) {
                        showMessage("Downloaded update, but could not launch installer.")
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            updateDownloadState = UpdateDownloadState.NeedsInstallPermission(
                                apkPath = apkFile.absolutePath,
                                versionTag = release.tagName
                            )
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateDownloadState = UpdateDownloadState.Error(
                            err.message ?: "Download failed. Check network connection."
                        )
                    )
                }
            }
        }
    }

    fun installReadyUpdate() {
        val downloadState = _uiState.value.updateDownloadState
        val path = when (downloadState) {
            is UpdateDownloadState.ReadyToInstall -> downloadState.apkPath
            is UpdateDownloadState.NeedsInstallPermission -> downloadState.apkPath
            else -> return
        }
        val file = File(path)
        if (!file.exists()) {
            _uiState.update { it.copy(updateDownloadState = UpdateDownloadState.Idle) }
            startUpdateDownload()
            return
        }
        if (!PermissionsHelper.canInstallUnknownApps(app)) {
            _uiState.update {
                it.copy(
                    updateDownloadState = UpdateDownloadState.NeedsInstallPermission(
                        apkPath = path,
                        versionTag = _uiState.value.availableUpdate?.tagName ?: ""
                    )
                )
            }
            return
        }
        if (!UpdateChecker.launchApkInstaller(app, file)) {
            showMessage("Could not start Android package installer.")
        }
    }

    fun openReleaseInBrowser() {
        val url = _uiState.value.availableUpdate?.htmlUrl ?: return
        UpdateChecker.openReleasePage(app, url)
    }
}
