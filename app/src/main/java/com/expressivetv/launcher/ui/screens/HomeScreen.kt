package com.expressivetv.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expressivetv.launcher.data.AppEntry
import com.expressivetv.launcher.data.ContextMenuState
import com.expressivetv.launcher.data.NavTab
import com.expressivetv.launcher.ui.LauncherUiState
import com.expressivetv.launcher.ui.components.AppTile
import com.expressivetv.launcher.ui.components.ExpressivePillButton
import com.expressivetv.launcher.ui.components.HomeTopBar
import com.expressivetv.launcher.ui.components.MoveModeBanner
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun HomeScreen(
    state: LauncherUiState,
    loadIcon: suspend (String) -> ImageBitmap?,
    onSelectTab: (NavTab) -> Unit,
    onNetworkClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onAppFocused: (String) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenContextMenu: (ContextMenuState) -> Unit,
    onMoveBy: (Int) -> Unit,
    onSwapWith: (String) -> Unit,
    onFinishMove: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    val firstFavoriteFocus = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    val movingApp = remember(state.movingPackage, state.installedApps) {
        state.movingPackage?.let { pkg -> state.installedApps.firstOrNull { it.packageName == pkg } }
    }

    LaunchedEffect(state.favoriteApps.isNotEmpty()) {
        if (state.favoriteApps.isNotEmpty() && state.contextMenu == null) {
            runCatching { firstFavoriteFocus.requestFocus() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (state.movingPackage != null && event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft -> {
                            onMoveBy(-1)
                            true
                        }
                        Key.DirectionRight -> {
                            onMoveBy(1)
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .verticalScroll(scrollState)
            .padding(horizontal = 36.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        HomeTopBar(
            activeTab = NavTab.HOME,
            networkStatus = state.networkStatus,
            clockFormatMode = state.settings.clockFormatMode,
            showDate = state.settings.showDateOnHome,
            onSelectTab = onSelectTab,
            onNetworkClick = onNetworkClick,
            onAvatarClick = onAvatarClick
        )

        if (movingApp != null) {
            MoveModeBanner(
                appLabel = movingApp.label,
                onDone = onFinishMove
            )
        }

        // FAVORITES row matching Screenshot 1
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "FAVORITES",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = colors.secondary
            )

            if (state.favoriteApps.isEmpty() && !state.isLoadingApps) {
                EmptySectionCard(
                    message = "No favorites pinned yet. Open All Apps and press Menu / Gamepad X or hold OK to pin apps.",
                    actionText = "Browse All Apps",
                    onAction = { onSelectTab(NavTab.ALL_APPS) }
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val spacing = 16.dp
                    val visibleColumns = if (maxWidth < 560.dp) 3 else 6
                    val tileWidth: Dp = (maxWidth - spacing * (visibleColumns - 1)) / visibleColumns

                    if (state.favoriteApps.size <= visibleColumns) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing)
                        ) {
                            state.favoriteApps.forEachIndexed { index, app ->
                                val tileModifier = Modifier
                                    .width(tileWidth)
                                    .then(
                                        if (index == 0) {
                                            Modifier.focusRequester(firstFavoriteFocus)
                                        } else {
                                            Modifier
                                        }
                                    )
                                AppTile(
                                    app = app,
                                    loadIcon = loadIcon,
                                    labelInsideCard = false,
                                    showLabel = state.settings.showFavoritesLabels,
                                    iconFitMode = state.settings.iconFitMode,
                                    iconPaddingMode = state.settings.iconPaddingMode,
                                    monochromeIcons = state.settings.monochromeIcons,
                                    isMoving = state.movingPackage == app.packageName,
                                    onFocused = { onAppFocused(app.packageName) },
                                    onClick = {
                                        if (state.movingPackage != null) {
                                            onSwapWith(app.packageName)
                                        } else {
                                            onLaunchApp(app)
                                        }
                                    },
                                    onOpenContextMenu = onOpenContextMenu,
                                    modifier = tileModifier
                                )
                            }
                        }
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(
                                items = state.favoriteApps,
                                key = { it.packageName }
                            ) { app ->
                                val isFirst = state.favoriteApps.firstOrNull()?.packageName == app.packageName
                                AppTile(
                                    app = app,
                                    loadIcon = loadIcon,
                                    labelInsideCard = false,
                                    showLabel = state.settings.showFavoritesLabels,
                                    iconFitMode = state.settings.iconFitMode,
                                    iconPaddingMode = state.settings.iconPaddingMode,
                                    monochromeIcons = state.settings.monochromeIcons,
                                    isMoving = state.movingPackage == app.packageName,
                                    onFocused = { onAppFocused(app.packageName) },
                                    onClick = {
                                        if (state.movingPackage != null) {
                                            onSwapWith(app.packageName)
                                        } else {
                                            onLaunchApp(app)
                                        }
                                    },
                                    onOpenContextMenu = onOpenContextMenu,
                                    modifier = Modifier
                                        .width(tileWidth)
                                        .then(
                                            if (isFirst) Modifier.focusRequester(firstFavoriteFocus)
                                            else Modifier
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // APPS & TOOLS row matching Screenshot 1
        if (state.settings.showAppsAndToolsRow) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "APPS & TOOLS",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = colors.secondary
                )

                if (state.appsAndTools.isEmpty() && !state.isLoadingApps) {
                    EmptySectionCard(
                        message = "All installed apps are currently pinned or hidden.",
                        actionText = "Open All Apps",
                        onAction = { onSelectTab(NavTab.ALL_APPS) }
                    )
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val spacing = 16.dp
                        val visibleColumns = if (maxWidth < 560.dp) 3 else 6
                        val tileWidth: Dp = (maxWidth - spacing * (visibleColumns - 1)) / visibleColumns

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(
                                items = state.appsAndTools,
                                key = { it.packageName }
                            ) { app ->
                                AppTile(
                                    app = app,
                                    loadIcon = loadIcon,
                                    labelInsideCard = false,
                                    showLabel = state.settings.showFavoritesLabels,
                                    iconFitMode = state.settings.iconFitMode,
                                    iconPaddingMode = state.settings.iconPaddingMode,
                                    monochromeIcons = state.settings.monochromeIcons,
                                    isMoving = state.movingPackage == app.packageName,
                                    onFocused = { onAppFocused(app.packageName) },
                                    onClick = {
                                        if (state.movingPackage != null) {
                                            onSwapWith(app.packageName)
                                        } else {
                                            onLaunchApp(app)
                                        }
                                    },
                                    onOpenContextMenu = onOpenContextMenu,
                                    modifier = Modifier.width(tileWidth)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun EmptySectionCard(
    message: String,
    actionText: String,
    onAction: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, theme.shapes.cardShape)
            .border(1.dp, colors.outline, theme.shapes.cardShape)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceMuted,
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        )
        ExpressivePillButton(
            text = actionText,
            isPrimary = true,
            onClick = onAction
        )
    }
}
