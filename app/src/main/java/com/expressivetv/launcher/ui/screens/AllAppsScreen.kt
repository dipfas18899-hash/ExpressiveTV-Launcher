package com.expressivetv.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expressivetv.launcher.data.AppEntry
import com.expressivetv.launcher.data.AppFilter
import com.expressivetv.launcher.data.ContextMenuState
import com.expressivetv.launcher.data.GridColumnMode
import com.expressivetv.launcher.ui.LauncherUiState
import com.expressivetv.launcher.ui.components.AppTile
import com.expressivetv.launcher.ui.components.DrawerTopBar
import com.expressivetv.launcher.ui.components.MoveModeBanner
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun AllAppsScreen(
    state: LauncherUiState,
    loadIcon: suspend (String) -> ImageBitmap?,
    onBackHome: () -> Unit,
    onNetworkClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (AppFilter) -> Unit,
    onAppFocused: (String) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenContextMenu: (ContextMenuState) -> Unit,
    onMoveBy: (Int) -> Unit,
    onSwapWith: (String) -> Unit,
    onFinishMove: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    val movingApp = remember(state.movingPackage, state.installedApps) {
        state.movingPackage?.let { pkg -> state.installedApps.firstOrNull { it.packageName == pkg } }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth < 560.dp -> 3
            state.settings.gridColumnMode == GridColumnMode.FIVE -> 5
            else -> 6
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
                            Key.DirectionUp -> {
                                onMoveBy(-columnCount)
                                true
                            }
                            Key.DirectionDown -> {
                                onMoveBy(columnCount)
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .padding(horizontal = 36.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DrawerTopBar(
                title = "All Apps",
                appCount = state.filteredApps.size,
                searchQuery = state.searchQuery,
                focusSearchTrigger = state.focusSearchTrigger,
                networkStatus = state.networkStatus,
                clockFormatMode = state.settings.clockFormatMode,
                onBadgeClick = onBackHome,
                onSearchQueryChange = onSearchQueryChange,
                onNetworkClick = onNetworkClick
            )

            // Centered filter chips matching Screenshot 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppFilter.entries.forEach { filter ->
                    FilterChipPill(
                        label = filter.label,
                        selected = filter == state.activeFilter,
                        onClick = { onSelectFilter(filter) }
                    )
                }
            }

            if (movingApp != null) {
                MoveModeBanner(
                    appLabel = movingApp.label,
                    onDone = onFinishMove
                )
            }

            if (state.filteredApps.isEmpty() && !state.isLoadingApps) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .background(colors.surface, theme.shapes.cardShape)
                            .border(1.dp, colors.outline, theme.shapes.cardShape)
                            .padding(horizontal = 32.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = when {
                                state.searchQuery.isNotBlank() -> "No apps match \"${state.searchQuery}\""
                                state.activeFilter == AppFilter.HIDDEN -> "No hidden apps"
                                state.activeFilter == AppFilter.SIDELOADED -> "No sideloaded mobile apps found"
                                state.activeFilter == AppFilter.TV_APPS -> "No TV Leanback apps found"
                                else -> "No installed apps found"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Try switching filters or clearing the search query.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceMuted
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    items(
                        items = state.filteredApps,
                        key = { it.packageName }
                    ) { app ->
                        AppTile(
                            app = app,
                            loadIcon = loadIcon,
                            labelInsideCard = true,
                            showLabel = true,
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
                            onOpenContextMenu = onOpenContextMenu
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalExpressiveTheme.current.colors
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.primary else colors.surface)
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
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (selected) colors.onPrimary else colors.onSurface,
            maxLines = 1
        )
    }
}
