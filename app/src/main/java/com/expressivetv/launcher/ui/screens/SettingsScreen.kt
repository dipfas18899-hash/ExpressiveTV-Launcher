package com.expressivetv.launcher.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expressivetv.launcher.BuildConfig
import com.expressivetv.launcher.data.AnimationSpeed
import com.expressivetv.launcher.data.ClockFormatMode
import com.expressivetv.launcher.data.CornerStyle
import com.expressivetv.launcher.data.ExpressivePaletteId
import com.expressivetv.launcher.data.FocusScaleStrength
import com.expressivetv.launcher.data.GridColumnMode
import com.expressivetv.launcher.data.IconFitMode
import com.expressivetv.launcher.data.IconPaddingMode
import com.expressivetv.launcher.data.SettingsSection
import com.expressivetv.launcher.data.TypographyScale
import com.expressivetv.launcher.system.SystemActions
import com.expressivetv.launcher.system.SystemTweaks
import com.expressivetv.launcher.ui.LauncherUiState
import com.expressivetv.launcher.ui.components.ExpressivePillButton
import com.expressivetv.launcher.ui.components.ExpressiveSegmentedSelector
import com.expressivetv.launcher.ui.components.ExpressiveStepSlider
import com.expressivetv.launcher.ui.components.ExpressiveToggleSwitch
import com.expressivetv.launcher.ui.components.SettingsTopBar
import com.expressivetv.launcher.ui.theme.ColorPalettes
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onSelectSection: (SettingsSection) -> Unit,
    onBackHome: () -> Unit,
    onNetworkClick: () -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onSelectPalette: (ExpressivePaletteId) -> Unit,
    onSelectCornerStyle: (CornerStyle) -> Unit,
    onSelectTypographyScale: (TypographyScale) -> Unit,
    onSelectAnimationSpeed: (AnimationSpeed) -> Unit,
    onSelectFocusScale: (FocusScaleStrength) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onPrivateDnsDraftChange: (String) -> Unit,
    onSavePrivateDnsHostname: () -> Unit,
    onTogglePrivateDns: (Boolean) -> Unit,
    onClearCacheClick: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onShowFavoritesLabelsChange: (Boolean) -> Unit,
    onShowAppsToolsRowChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    onClockFormatChange: (ClockFormatMode) -> Unit,
    onGridColumnModeChange: (GridColumnMode) -> Unit,
    onResetFavorites: () -> Unit,
    onUnhideAll: () -> Unit,
    onIconFitChange: (IconFitMode) -> Unit,
    onIconPaddingChange: (IconPaddingMode) -> Unit,
    onMonochromeIconsChange: (Boolean) -> Unit,
    onCopyAdbCommand: () -> Unit,
    onOpenPermissionsChecklist: () -> Unit,
    onCheckForUpdates: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        SettingsTopBar(
            section = state.activeSettingsSection,
            networkStatus = state.networkStatus,
            batteryStatus = state.batteryStatus,
            clockFormatMode = state.settings.clockFormatMode,
            onBackHome = onBackHome,
            onNetworkClick = onNetworkClick,
            onAvatarClick = { onSelectSection(SettingsSection.HOME_DOCK) }
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isCompactPortrait = maxWidth < 640.dp
            if (isCompactPortrait) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SettingsSection.entries.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { section ->
                                    SidebarNavItem(
                                        section = section,
                                        selected = section == state.activeSettingsSection,
                                        onClick = { onSelectSection(section) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    SettingsDetailPane(
                        state = state,
                        onDynamicColorChange = onDynamicColorChange,
                        onSelectPalette = onSelectPalette,
                        onSelectCornerStyle = onSelectCornerStyle,
                        onSelectTypographyScale = onSelectTypographyScale,
                        onSelectAnimationSpeed = onSelectAnimationSpeed,
                        onSelectFocusScale = onSelectFocusScale,
                        onPickWallpaper = onPickWallpaper,
                        onClearWallpaper = onClearWallpaper,
                        onSetDefaultLauncher = onSetDefaultLauncher,
                        onPrivateDnsDraftChange = onPrivateDnsDraftChange,
                        onSavePrivateDnsHostname = onSavePrivateDnsHostname,
                        onTogglePrivateDns = onTogglePrivateDns,
                        onClearCacheClick = onClearCacheClick,
                        onOpenStorageSettings = onOpenStorageSettings,
                        onExportSettings = onExportSettings,
                        onImportSettings = onImportSettings,
                        onShowFavoritesLabelsChange = onShowFavoritesLabelsChange,
                        onShowAppsToolsRowChange = onShowAppsToolsRowChange,
                        onShowDateChange = onShowDateChange,
                        onClockFormatChange = onClockFormatChange,
                        onGridColumnModeChange = onGridColumnModeChange,
                        onResetFavorites = onResetFavorites,
                        onUnhideAll = onUnhideAll,
                        onIconFitChange = onIconFitChange,
                        onIconPaddingChange = onIconPaddingChange,
                        onMonochromeIconsChange = onMonochromeIconsChange,
                        onCopyAdbCommand = onCopyAdbCommand,
                        onOpenPermissionsChecklist = onOpenPermissionsChecklist,
                        onCheckForUpdates = onCheckForUpdates,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    // Left sidebar matching Screenshots 3 & 4
                    Column(
                        modifier = Modifier
                            .width(264.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsSection.entries.forEach { section ->
                            SidebarNavItem(
                                section = section,
                                selected = section == state.activeSettingsSection,
                                onClick = { onSelectSection(section) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    SettingsDetailPane(
                        state = state,
                        onDynamicColorChange = onDynamicColorChange,
                        onSelectPalette = onSelectPalette,
                        onSelectCornerStyle = onSelectCornerStyle,
                        onSelectTypographyScale = onSelectTypographyScale,
                        onSelectAnimationSpeed = onSelectAnimationSpeed,
                        onSelectFocusScale = onSelectFocusScale,
                        onPickWallpaper = onPickWallpaper,
                        onClearWallpaper = onClearWallpaper,
                        onSetDefaultLauncher = onSetDefaultLauncher,
                        onPrivateDnsDraftChange = onPrivateDnsDraftChange,
                        onSavePrivateDnsHostname = onSavePrivateDnsHostname,
                        onTogglePrivateDns = onTogglePrivateDns,
                        onClearCacheClick = onClearCacheClick,
                        onOpenStorageSettings = onOpenStorageSettings,
                        onExportSettings = onExportSettings,
                        onImportSettings = onImportSettings,
                        onShowFavoritesLabelsChange = onShowFavoritesLabelsChange,
                        onShowAppsToolsRowChange = onShowAppsToolsRowChange,
                        onShowDateChange = onShowDateChange,
                        onClockFormatChange = onClockFormatChange,
                        onGridColumnModeChange = onGridColumnModeChange,
                        onResetFavorites = onResetFavorites,
                        onUnhideAll = onUnhideAll,
                        onIconFitChange = onIconFitChange,
                        onIconPaddingChange = onIconPaddingChange,
                        onMonochromeIconsChange = onMonochromeIconsChange,
                        onCopyAdbCommand = onCopyAdbCommand,
                        onOpenPermissionsChecklist = onOpenPermissionsChecklist,
                        onCheckForUpdates = onCheckForUpdates,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    section: SettingsSection,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalExpressiveTheme.current.colors
    var isFocused by remember { mutableStateOf(false) }
    val icon: ImageVector = when (section) {
        SettingsSection.APPEARANCE -> Icons.Rounded.Palette
        SettingsSection.WALLPAPER -> Icons.Rounded.Wallpaper
        SettingsSection.HOME_DOCK -> Icons.Rounded.Home
        SettingsSection.ICON_STYLE -> Icons.Rounded.Apps
        SettingsSection.MOTION_SPEED -> Icons.Rounded.Speed
        SettingsSection.SYSTEM_TWEAKS -> Icons.Rounded.Memory
    }

    val bg = if (selected) colors.primary else colors.surface
    val fg = if (selected) colors.onPrimary else colors.onSurface

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .then(
                if (isFocused) {
                    Modifier.border(
                        width = 2.5.dp,
                        color = if (selected) colors.onSurface else colors.primary,
                        shape = RoundedCornerShape(50)
                    )
                } else {
                    Modifier
                }
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = section.label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsDetailPane(
    state: LauncherUiState,
    onDynamicColorChange: (Boolean) -> Unit,
    onSelectPalette: (ExpressivePaletteId) -> Unit,
    onSelectCornerStyle: (CornerStyle) -> Unit,
    onSelectTypographyScale: (TypographyScale) -> Unit,
    onSelectAnimationSpeed: (AnimationSpeed) -> Unit,
    onSelectFocusScale: (FocusScaleStrength) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onPrivateDnsDraftChange: (String) -> Unit,
    onSavePrivateDnsHostname: () -> Unit,
    onTogglePrivateDns: (Boolean) -> Unit,
    onClearCacheClick: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onShowFavoritesLabelsChange: (Boolean) -> Unit,
    onShowAppsToolsRowChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    onClockFormatChange: (ClockFormatMode) -> Unit,
    onGridColumnModeChange: (GridColumnMode) -> Unit,
    onResetFavorites: () -> Unit,
    onUnhideAll: () -> Unit,
    onIconFitChange: (IconFitMode) -> Unit,
    onIconPaddingChange: (IconPaddingMode) -> Unit,
    onMonochromeIconsChange: (Boolean) -> Unit,
    onCopyAdbCommand: () -> Unit,
    onOpenPermissionsChecklist: () -> Unit,
    onCheckForUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (state.activeSettingsSection) {
            SettingsSection.APPEARANCE -> AppearancePane(
                state = state,
                onDynamicColorChange = onDynamicColorChange,
                onSelectPalette = onSelectPalette,
                onSelectCornerStyle = onSelectCornerStyle,
                onSelectTypographyScale = onSelectTypographyScale
            )

            SettingsSection.WALLPAPER -> WallpaperPane(
                state = state,
                onPickWallpaper = onPickWallpaper,
                onClearWallpaper = onClearWallpaper,
                onDynamicColorChange = onDynamicColorChange
            )

            SettingsSection.HOME_DOCK -> HomeDockPane(
                state = state,
                onShowFavoritesLabelsChange = onShowFavoritesLabelsChange,
                onShowAppsToolsRowChange = onShowAppsToolsRowChange,
                onShowDateChange = onShowDateChange,
                onClockFormatChange = onClockFormatChange,
                onGridColumnModeChange = onGridColumnModeChange,
                onResetFavorites = onResetFavorites,
                onUnhideAll = onUnhideAll
            )

            SettingsSection.ICON_STYLE -> IconStylePane(
                state = state,
                onIconFitChange = onIconFitChange,
                onIconPaddingChange = onIconPaddingChange,
                onMonochromeIconsChange = onMonochromeIconsChange
            )

            SettingsSection.MOTION_SPEED -> MotionSpeedPane(
                state = state,
                onSelectAnimationSpeed = onSelectAnimationSpeed,
                onSelectFocusScale = onSelectFocusScale,
                onCopyAdbCommand = onCopyAdbCommand
            )

            SettingsSection.SYSTEM_TWEAKS -> SystemTweaksPane(
                state = state,
                onSetDefaultLauncher = onSetDefaultLauncher,
                onSelectAnimationSpeed = onSelectAnimationSpeed,
                onPrivateDnsDraftChange = onPrivateDnsDraftChange,
                onSavePrivateDnsHostname = onSavePrivateDnsHostname,
                onTogglePrivateDns = onTogglePrivateDns,
                onClearCacheClick = onClearCacheClick,
                onOpenStorageSettings = onOpenStorageSettings,
                onExportSettings = onExportSettings,
                onImportSettings = onImportSettings,
                onPickWallpaper = onPickWallpaper,
                onOpenPermissionsChecklist = onOpenPermissionsChecklist,
                onCheckForUpdates = onCheckForUpdates
            )
        }
    }
}

@Composable
private fun AppearancePane(
    state: LauncherUiState,
    onDynamicColorChange: (Boolean) -> Unit,
    onSelectPalette: (ExpressivePaletteId) -> Unit,
    onSelectCornerStyle: (CornerStyle) -> Unit,
    onSelectTypographyScale: (TypographyScale) -> Unit
) {
    val colors = LocalExpressiveTheme.current.colors
    val settings = state.settings

    SectionHeader(
        title = "Appearance & Themes",
        subtitle = "Settings > Appearance & Themes"
    )

    // Dynamic Color from Wallpaper
    SettingsRowCard(
        title = "Dynamic Color from Wallpaper",
        subtitle = if (settings.dynamicPalette != null) {
            "Automatically extract harmonious colors from your active wallpaper"
        } else {
            "Automatically extract harmonious colors (pick a wallpaper image first)"
        }
    ) {
        ExpressiveToggleSwitch(
            checked = settings.dynamicColorEnabled,
            onCheckedChange = onDynamicColorChange
        )
    }

    // Preset Expressive Palettes (6 circular swatches matching Screenshot 3)
    SettingsBlockCard(
        title = "Preset Expressive Palettes",
        subtitle = "Choose a coordinated color harmony"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ExpressivePaletteId.entries.forEach { paletteId ->
                val swatchColor = ColorPalettes.forPreset(paletteId).swatchPreview
                val isSelected = !settings.dynamicColorEnabled && settings.paletteId == paletteId
                var isFocused by remember { mutableStateOf(false) }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            role = Role.RadioButton,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectPalette(paletteId) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected || isFocused) {
                                    Modifier.border(
                                        width = 2.5.dp,
                                        color = if (isFocused) colors.onSurface else swatchColor,
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .onFocusChanged { isFocused = it.isFocused }
                            .focusable()
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(swatchColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${paletteId.label} selected",
                                tint = Color(0xFF1B1822),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = paletteId.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) colors.onSurface else colors.onSurfaceMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }

    // Corner Shape
    SettingsRowCard(
        title = "Corner Shape",
        subtitle = "Adjust roundness of UI cards, containers, and app icons"
    ) {
        ExpressiveSegmentedSelector(
            options = CornerStyle.entries,
            selectedOption = settings.cornerStyle,
            labelProvider = { it.label },
            onSelect = onSelectCornerStyle
        )
    }

    // Typography Scale
    SettingsRowCard(
        title = "Typography Scale",
        subtitle = "Set font size and heading weight across the interface"
    ) {
        ExpressiveStepSlider(
            labels = TypographyScale.entries.map { it.label },
            selectedIndex = TypographyScale.entries.indexOf(settings.typographyScale),
            onSelectIndex = { idx -> onSelectTypographyScale(TypographyScale.entries[idx]) },
            modifier = Modifier.width(260.dp)
        )
    }
}

@Composable
private fun SystemTweaksPane(
    state: LauncherUiState,
    onSetDefaultLauncher: () -> Unit,
    onSelectAnimationSpeed: (AnimationSpeed) -> Unit,
    onPrivateDnsDraftChange: (String) -> Unit,
    onSavePrivateDnsHostname: () -> Unit,
    onTogglePrivateDns: (Boolean) -> Unit,
    onClearCacheClick: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onPickWallpaper: () -> Unit,
    onOpenPermissionsChecklist: () -> Unit,
    onCheckForUpdates: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    SectionHeader(
        title = "System & Tweaks",
        subtitle = "Optimize performance, cache, and system behavior"
    )

    // Row 1: Default Launcher + Animation Speed (2-column split matching Screenshot 4)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(theme.shapes.cardShape)
                .background(colors.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Default Launcher",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Text(
                    text = "Current: ${state.defaultLauncherStatus.currentLauncherLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.defaultLauncherStatus.isDefault) colors.success
                                else colors.primary
                            )
                    )
                    Text(
                        text = if (state.defaultLauncherStatus.isDefault) "Active" else "Not Default",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.defaultLauncherStatus.isDefault) colors.success else colors.onSurfaceMuted
                    )
                }
                ExpressivePillButton(
                    text = "Set as Default",
                    isPrimary = false,
                    isOutlined = true,
                    onClick = onSetDefaultLauncher
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(theme.shapes.cardShape)
                .background(colors.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Animation Speed",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Text(
                    text = "UI transition & navigation scale",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceMuted
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimationSpeed.entries.forEach { speed ->
                    val selected = speed == state.settings.animationSpeed
                    ExpressivePillButton(
                        text = speed.label,
                        isPrimary = selected,
                        isOutlined = !selected,
                        onClick = { onSelectAnimationSpeed(speed) }
                    )
                }
            }
        }
    }

    // Private DNS Ad-Blocker
    SettingsRowCard(
        title = "Private DNS Ad-Blocker",
        subtitle = if (!state.privateDnsStatus.isSupported) {
            "Requires Android 9.0 (API 28) or newer"
        } else if (!state.privateDnsStatus.hasPermission) {
            "Block tracking & intrusive advertisements (requires WRITE_SECURE_SETTINGS)"
        } else if (state.privateDnsStatus.isEnabled) {
            "Active DNS-over-TLS: ${state.privateDnsStatus.hostname}"
        } else {
            "Block tracking & intrusive advertisements"
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            var hostFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .width(218.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.background)
                    .border(
                        width = if (hostFocused) 2.dp else 1.2.dp,
                        color = if (hostFocused) colors.primary else colors.outline,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                BasicTextField(
                    value = state.privateDnsDraft,
                    onValueChange = onPrivateDnsDraftChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSavePrivateDnsHostname() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { hostFocused = it.isFocused }
                )
            }
            ExpressiveToggleSwitch(
                checked = state.privateDnsStatus.isEnabled,
                onCheckedChange = onTogglePrivateDns
            )
        }
    }

    // App Cache Cleaner (100% real metrics only — zero hardcoded MB values)
    val cache = state.cacheStatsStatus
    val cacheSubtitle = buildString {
        append("Free up storage & background RAM")
        if (cache.totalRamBytes > 0L) {
            append(" • ${SystemActions.formatBytes(cache.availableRamBytes)} / ${SystemActions.formatBytes(cache.totalRamBytes)} RAM free")
        }
    }
    val cacheButtonLabel = when {
        cache.isScanning -> "Cleaning..."
        cache.totalCacheBytes != null -> "Clear Cache • ${SystemActions.formatBytes(cache.totalCacheBytes)}"
        else -> "Free Cache • ${SystemActions.formatBytes(cache.launcherCacheBytes)}"
    }
    SettingsRowCard(
        title = "App Cache Cleaner",
        subtitle = cacheSubtitle
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!cache.hasUsagePermission) {
                ExpressivePillButton(
                    text = "Storage",
                    isPrimary = false,
                    isOutlined = true,
                    onClick = onOpenStorageSettings
                )
            }
            ExpressivePillButton(
                text = cacheButtonLabel,
                isPrimary = true,
                enabled = !cache.isScanning,
                onClick = onClearCacheClick
            )
        }
    }

    // Backup & Restore Settings (SAF JSON)
    SettingsRowCard(
        title = "Backup & Restore Settings",
        subtitle = "Save or restore pinned apps, hidden apps, custom order, and themes"
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpressivePillButton(
                text = "Export Settings",
                isPrimary = false,
                isOutlined = true,
                onClick = onExportSettings
            )
            ExpressivePillButton(
                text = "Import Settings",
                isPrimary = false,
                isOutlined = true,
                onClick = onImportSettings
            )
        }
    }

    // Wallpaper Source
    SettingsRowCard(
        title = "Wallpaper Source",
        subtitle = state.settings.wallpaperLabel?.let { "Active: $it" }
            ?: "Select background image or dynamic theme"
    ) {
        ExpressivePillButton(
            text = "Local Storage Picker",
            leadingIcon = Icons.Rounded.FolderOpen,
            isPrimary = false,
            isOutlined = true,
            onClick = onPickWallpaper
        )
    }

    // Permissions Status shortcut
    val perms = state.permissionsSnapshot
    SettingsRowCard(
        title = "Permissions Status",
        subtitle = buildString {
            append("${perms.grantedCount} / ${perms.requiredCount} core permissions granted")
            if (perms.writeSecureSettingsGranted) {
                append(" • Secure Settings ADB active")
            } else {
                append(" • Optional ADB command available")
            }
        }
    ) {
        ExpressivePillButton(
            text = "Manage Permissions",
            leadingIcon = Icons.Rounded.Security,
            isPrimary = false,
            isOutlined = true,
            onClick = onOpenPermissionsChecklist
        )
    }

    // In-App GitHub Releases Updater
    val updateSubtitle = when {
        state.isCheckingUpdates -> "Checking GitHub Releases for v${BuildConfig.VERSION_NAME}..."
        state.availableUpdate != null -> "Installed: v${BuildConfig.VERSION_NAME} • Update available: ${state.availableUpdate.tagName}"
        else -> "Installed: v${BuildConfig.VERSION_NAME} • Checks GitHub Releases automatically"
    }
    SettingsRowCard(
        title = "App Updates",
        subtitle = updateSubtitle
    ) {
        ExpressivePillButton(
            text = when {
                state.isCheckingUpdates -> "Checking..."
                state.availableUpdate != null -> "View Update"
                else -> "Check for Updates"
            },
            leadingIcon = Icons.Rounded.SystemUpdate,
            isPrimary = state.availableUpdate != null,
            isOutlined = state.availableUpdate == null,
            enabled = !state.isCheckingUpdates,
            onClick = onCheckForUpdates
        )
    }
}

@Composable
private fun WallpaperPane(
    state: LauncherUiState,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onDynamicColorChange: (Boolean) -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    SectionHeader(
        title = "Wallpaper",
        subtitle = "Settings > Wallpaper"
    )

    SettingsBlockCard(
        title = "Active Background",
        subtitle = state.settings.wallpaperLabel ?: "Solid Material 3 Expressive surface"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .aspectRatio(16f / 9f)
                    .clip(theme.shapes.cardShape)
                    .background(colors.background)
                    .border(2.dp, colors.outline, theme.shapes.cardShape),
                contentAlignment = Alignment.Center
            ) {
                if (state.wallpaperBitmap != null) {
                    Image(
                        bitmap = state.wallpaperBitmap,
                        contentDescription = "Selected wallpaper preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "Solid Theme Fill",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceMuted
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExpressivePillButton(
                    text = "Local Storage Picker",
                    leadingIcon = Icons.Rounded.FolderOpen,
                    isPrimary = true,
                    onClick = onPickWallpaper
                )
                if (state.settings.wallpaperPath != null) {
                    ExpressivePillButton(
                        text = "Reset to Solid Background",
                        isPrimary = false,
                        isOutlined = true,
                        onClick = onClearWallpaper
                    )
                }
            }
        }
    }

    SettingsRowCard(
        title = "Use Extracted Wallpaper Palette",
        subtitle = if (state.settings.dynamicPalette != null) {
            "Applies Palette API colors extracted from your selected image"
        } else {
            "Pick an image first to extract harmonious colors"
        }
    ) {
        ExpressiveToggleSwitch(
            checked = state.settings.dynamicColorEnabled,
            onCheckedChange = onDynamicColorChange
        )
    }

    state.settings.dynamicPalette?.let { dyn ->
        SettingsBlockCard(
            title = "Extracted Swatches",
            subtitle = "Live Palette API output from your wallpaper"
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                listOf(
                    "Primary" to Color(dyn.primaryArgb.toInt()),
                    "Secondary" to Color(dyn.secondaryArgb.toInt()),
                    "Background" to Color(dyn.backgroundArgb.toInt()),
                    "Surface" to Color(dyn.surfaceArgb.toInt()),
                    "Raised" to Color(dyn.surfaceContainerHighArgb.toInt())
                ).forEach { (name, swatch) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(1.5.dp, colors.outline, CircleShape)
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDockPane(
    state: LauncherUiState,
    onShowFavoritesLabelsChange: (Boolean) -> Unit,
    onShowAppsToolsRowChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    onClockFormatChange: (ClockFormatMode) -> Unit,
    onGridColumnModeChange: (GridColumnMode) -> Unit,
    onResetFavorites: () -> Unit,
    onUnhideAll: () -> Unit
) {
    val s = state.settings
    SectionHeader(
        title = "Home & Dock",
        subtitle = "Settings > Home & Dock"
    )

    SettingsRowCard(
        title = "Show Favorites Labels",
        subtitle = "Display app names underneath Home screen tiles"
    ) {
        ExpressiveToggleSwitch(checked = s.showFavoritesLabels, onCheckedChange = onShowFavoritesLabelsChange)
    }

    SettingsRowCard(
        title = "Show Apps & Tools Row",
        subtitle = "Show the second horizontal row of installed apps on Home"
    ) {
        ExpressiveToggleSwitch(checked = s.showAppsAndToolsRow, onCheckedChange = onShowAppsToolsRowChange)
    }

    SettingsRowCard(
        title = "Show Date in Top Bar",
        subtitle = "Display live date pill beside the clock on Home"
    ) {
        ExpressiveToggleSwitch(checked = s.showDateOnHome, onCheckedChange = onShowDateChange)
    }

    SettingsRowCard(
        title = "Clock Format",
        subtitle = "Follow system locale or force 12-hour / 24-hour time"
    ) {
        ExpressiveSegmentedSelector(
            options = ClockFormatMode.entries,
            selectedOption = s.clockFormatMode,
            labelProvider = { it.label },
            onSelect = onClockFormatChange
        )
    }

    SettingsRowCard(
        title = "All Apps Grid Columns",
        subtitle = "Desktop / TV column count (phones automatically adapt to 3)"
    ) {
        ExpressiveSegmentedSelector(
            options = GridColumnMode.entries,
            selectedOption = s.gridColumnMode,
            labelProvider = { it.label },
            onSelect = onGridColumnModeChange
        )
    }

    SettingsRowCard(
        title = "Manage App Curation",
        subtitle = "${state.favoriteApps.size} pinned • ${s.hiddenPackages.size} hidden • ${state.installedApps.size} installed"
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressivePillButton(
                text = "Reset Favorites",
                isPrimary = false,
                isOutlined = true,
                onClick = onResetFavorites
            )
            ExpressivePillButton(
                text = "Unhide All (${s.hiddenPackages.size})",
                isPrimary = s.hiddenPackages.isNotEmpty(),
                isOutlined = s.hiddenPackages.isEmpty(),
                enabled = s.hiddenPackages.isNotEmpty(),
                onClick = onUnhideAll
            )
        }
    }
}

@Composable
private fun IconStylePane(
    state: LauncherUiState,
    onIconFitChange: (IconFitMode) -> Unit,
    onIconPaddingChange: (IconPaddingMode) -> Unit,
    onMonochromeIconsChange: (Boolean) -> Unit
) {
    val s = state.settings
    SectionHeader(
        title = "Icon Style",
        subtitle = "Settings > Icon Style"
    )

    SettingsRowCard(
        title = "Icon Scaling",
        subtitle = "Choose whether app icons fit neatly inside tiles or crop to fill"
    ) {
        ExpressiveSegmentedSelector(
            options = IconFitMode.entries,
            selectedOption = s.iconFitMode,
            labelProvider = { it.label },
            onSelect = onIconFitChange
        )
    }

    SettingsRowCard(
        title = "Icon Padding",
        subtitle = "Adjust breathing room around each icon badge"
    ) {
        ExpressiveSegmentedSelector(
            options = IconPaddingMode.entries,
            selectedOption = s.iconPaddingMode,
            labelProvider = { it.label },
            onSelect = onIconPaddingChange
        )
    }

    SettingsRowCard(
        title = "Monochrome Icons",
        subtitle = "Render app icons in crisp grayscale for distraction-free minimalism"
    ) {
        ExpressiveToggleSwitch(
            checked = s.monochromeIcons,
            onCheckedChange = onMonochromeIconsChange
        )
    }
}

@Composable
private fun MotionSpeedPane(
    state: LauncherUiState,
    onSelectAnimationSpeed: (AnimationSpeed) -> Unit,
    onSelectFocusScale: (FocusScaleStrength) -> Unit,
    onCopyAdbCommand: () -> Unit
) {
    val colors = LocalExpressiveTheme.current.colors
    val sys = state.systemAnimationStatus

    SectionHeader(
        title = "Motion & Speed",
        subtitle = "Settings > Motion & Speed"
    )

    SettingsRowCard(
        title = "Animation Speed",
        subtitle = "Applies immediately to Compose transitions and system scale (with permission)"
    ) {
        ExpressiveSegmentedSelector(
            options = AnimationSpeed.entries,
            selectedOption = state.settings.animationSpeed,
            labelProvider = { it.label },
            onSelect = onSelectAnimationSpeed
        )
    }

    SettingsRowCard(
        title = "Focus Scale Effect",
        subtitle = "Spring zoom amount when moving D-pad or gamepad focus"
    ) {
        ExpressiveSegmentedSelector(
            options = FocusScaleStrength.entries,
            selectedOption = state.settings.focusScaleStrength,
            labelProvider = { it.label },
            onSelect = onSelectFocusScale
        )
    }

    SettingsBlockCard(
        title = "System Animation Scale Readout",
        subtitle = if (sys.hasPermission) {
            "WRITE_SECURE_SETTINGS granted — synced with Android Settings.Global"
        } else {
            "Grant WRITE_SECURE_SETTINGS via ADB to sync system-wide scales"
        }
    ) {
        val readout = buildString {
            append("Window: ${sys.windowScale?.toString() ?: "—"}x   •   ")
            append("Transition: ${sys.transitionScale?.toString() ?: "—"}x   •   ")
            append("Animator: ${sys.animatorScale?.toString() ?: "—"}x")
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = readout,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.primary
            )
            if (!sys.hasPermission) {
                ExpressivePillButton(
                    text = "Copy ADB Command",
                    isPrimary = false,
                    isOutlined = true,
                    onClick = onCopyAdbCommand
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    val colors = LocalExpressiveTheme.current.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceMuted
        )
    }
}

@Composable
private fun SettingsRowCard(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(theme.shapes.cardShape)
            .background(colors.surface)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceMuted
            )
        }
        trailing()
    }
}

@Composable
private fun SettingsBlockCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(theme.shapes.cardShape)
            .background(colors.surface)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceMuted
        )
        Spacer(Modifier.height(2.dp))
        content()
    }
}
