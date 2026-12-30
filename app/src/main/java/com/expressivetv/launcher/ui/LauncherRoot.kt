package com.expressivetv.launcher.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expressivetv.launcher.data.NavTab
import com.expressivetv.launcher.data.PermissionRequestType
import com.expressivetv.launcher.system.SystemActions
import com.expressivetv.launcher.system.SystemTweaks
import com.expressivetv.launcher.ui.components.AppContextMenuOverlay
import com.expressivetv.launcher.ui.components.ExpressivePermissionDialog
import com.expressivetv.launcher.ui.components.StatusToastPill
import com.expressivetv.launcher.ui.screens.AllAppsScreen
import com.expressivetv.launcher.ui.screens.HomeScreen
import com.expressivetv.launcher.ui.screens.SettingsScreen
import com.expressivetv.launcher.ui.theme.ExpressiveLauncherTheme
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun LauncherRoot(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.applyWallpaperUri(uri)
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }
        if (granted) {
            wallpaperPicker.launch(arrayOf("image/*"))
        } else {
            // SAF document picker works on Android TV/AOSP even without broad media permission.
            viewModel.showStoragePermissionPrompt()
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    val defaultLauncherIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatuses()
    }

    val launchWallpaperFlow = {
        val permissions = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES
            )
            else -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
        val alreadyGranted = permissions.any { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        if (alreadyGranted) {
            wallpaperPicker.launch(arrayOf("image/*"))
        } else {
            storagePermissionLauncher.launch(permissions)
        }
    }

    ExpressiveLauncherTheme(settings = state.settings) {
        val colors = LocalExpressiveTheme.current.colors

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            // Optional user-selected local wallpaper image (zero blur, zero glass, opaque UI cards).
            if (state.wallpaperBitmap != null) {
                Image(
                    bitmap = state.wallpaperBitmap!!,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            when (state.activeTab) {
                NavTab.HOME -> HomeScreen(
                    state = state,
                    loadIcon = viewModel::loadIcon,
                    onSelectTab = viewModel::selectTab,
                    onNetworkClick = viewModel::openNetworkSettingsApp,
                    onAvatarClick = { viewModel.selectTab(NavTab.SETTINGS) },
                    onAppFocused = viewModel::onAppFocused,
                    onLaunchApp = viewModel::launchApp,
                    onOpenContextMenu = viewModel::openContextMenu,
                    onMoveBy = viewModel::moveSelectedAppBy,
                    onSwapWith = viewModel::swapMovingAppWith,
                    onFinishMove = viewModel::finishMoveMode
                )

                NavTab.ALL_APPS, NavTab.SIDELOADED -> AllAppsScreen(
                    state = state,
                    loadIcon = viewModel::loadIcon,
                    onBackHome = { viewModel.selectTab(NavTab.HOME) },
                    onNetworkClick = viewModel::openNetworkSettingsApp,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onSelectFilter = viewModel::selectFilter,
                    onAppFocused = viewModel::onAppFocused,
                    onLaunchApp = viewModel::launchApp,
                    onOpenContextMenu = viewModel::openContextMenu,
                    onMoveBy = viewModel::moveSelectedAppBy,
                    onSwapWith = viewModel::swapMovingAppWith,
                    onFinishMove = viewModel::finishMoveMode
                )

                NavTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onSelectSection = viewModel::selectSettingsSection,
                    onBackHome = { viewModel.selectTab(NavTab.HOME) },
                    onNetworkClick = viewModel::openNetworkSettingsApp,
                    onDynamicColorChange = viewModel::setDynamicColorEnabled,
                    onSelectPalette = viewModel::selectPalette,
                    onSelectCornerStyle = viewModel::setCornerStyle,
                    onSelectTypographyScale = viewModel::setTypographyScale,
                    onSelectAnimationSpeed = viewModel::setAnimationSpeed,
                    onSelectFocusScale = viewModel::setFocusScaleStrength,
                    onPickWallpaper = launchWallpaperFlow,
                    onClearWallpaper = viewModel::clearWallpaper,
                    onSetDefaultLauncher = {
                        val intent = SystemActions.buildDefaultLauncherIntent(context)
                        if (intent != null) {
                            runCatching { defaultLauncherIntentLauncher.launch(intent) }
                                .onFailure { viewModel.showMessage("Could not open launcher chooser") }
                        }
                    },
                    onPrivateDnsDraftChange = viewModel::updatePrivateDnsDraft,
                    onSavePrivateDnsHostname = viewModel::savePrivateDnsHostname,
                    onTogglePrivateDns = viewModel::togglePrivateDns,
                    onClearCacheClick = viewModel::onClearCacheClicked,
                    onOpenStorageSettings = viewModel::openStorageSettingsFallback,
                    onExportSettings = {
                        exportBackupLauncher.launch("expressivetv-backup.json")
                    },
                    onImportSettings = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onShowFavoritesLabelsChange = viewModel::setShowFavoritesLabels,
                    onShowAppsToolsRowChange = viewModel::setShowAppsAndToolsRow,
                    onShowDateChange = viewModel::setShowDateOnHome,
                    onClockFormatChange = viewModel::setClockFormatMode,
                    onGridColumnModeChange = viewModel::setGridColumnMode,
                    onResetFavorites = viewModel::resetFavoritesToAuto,
                    onUnhideAll = viewModel::unhideAllApps,
                    onIconFitChange = viewModel::setIconFitMode,
                    onIconPaddingChange = viewModel::setIconPaddingMode,
                    onMonochromeIconsChange = viewModel::setMonochromeIcons,
                    onCopyAdbCommand = {
                        viewModel.copyCommand(
                            SystemTweaks.adbGrantSecureSettingsCommand(context.packageName)
                        )
                    }
                )
            }

            state.contextMenu?.let { menuState ->
                AppContextMenuOverlay(
                    state = menuState,
                    isPinned = menuState.app.packageName in state.settings.pinnedPackages,
                    isHidden = menuState.app.packageName in state.settings.hiddenPackages,
                    onPinToggle = { viewModel.togglePinFavorite(menuState.app) },
                    onMove = { viewModel.startMoveMode(menuState.app) },
                    onHideToggle = { viewModel.toggleHideApp(menuState.app) },
                    onAppInfo = { viewModel.openAppInfo(menuState.app) },
                    onUninstall = { viewModel.uninstallApp(menuState.app) },
                    onDismiss = viewModel::dismissContextMenu
                )
            }

            state.permissionPrompt?.let { prompt ->
                val secondaryAction = when (prompt.permissionType) {
                    PermissionRequestType.PACKAGE_USAGE_STATS -> ({
                        viewModel.dismissPermissionPrompt()
                        viewModel.runCacheAndMemoryCleanup()
                    })
                    PermissionRequestType.STORAGE_WALLPAPER -> ({
                        viewModel.dismissPermissionPrompt()
                        wallpaperPicker.launch(arrayOf("image/*"))
                    })
                    PermissionRequestType.WRITE_SECURE_SETTINGS -> null
                }
                val secondaryLabel = when (prompt.permissionType) {
                    PermissionRequestType.PACKAGE_USAGE_STATS -> "Clean Launcher & RAM"
                    PermissionRequestType.STORAGE_WALLPAPER -> "Use Document Picker"
                    PermissionRequestType.WRITE_SECURE_SETTINGS -> null
                }
                ExpressivePermissionDialog(
                    state = prompt,
                    onDismiss = viewModel::dismissPermissionPrompt,
                    onOpenSettings = { viewModel.onPermissionPromptAction(prompt.permissionType) },
                    onCopyCommand = viewModel::copyCommand,
                    onSecondaryAction = secondaryAction,
                    secondaryActionLabel = secondaryLabel
                )
            }

            state.statusMessage?.let { msg ->
                StatusToastPill(
                    message = msg,
                    onDismiss = viewModel::clearMessage,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp)
                )
            }
        }
    }
}
