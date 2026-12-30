package com.expressivetv.launcher.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.expressivetv.launcher.data.ContextMenuState
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme
import kotlin.math.roundToInt

@Composable
fun AppContextMenuOverlay(
    state: ContextMenuState,
    isPinned: Boolean,
    isHidden: Boolean,
    onPinToggle: () -> Unit,
    onMove: () -> Unit,
    onHideToggle: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    val density = LocalDensity.current
    val firstItemFocus = remember { FocusRequester() }

    LaunchedEffect(state.app.packageName) {
        runCatching { firstItemFocus.requestFocus() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        val containerW = with(density) { maxWidth.toPx() }
        val containerH = with(density) { maxHeight.toPx() }
        val menuWidthDp = 236.dp
        val menuW = with(density) { menuWidthDp.toPx() }
        val menuEstimatedH = with(density) { 290.dp.toPx() }
        val gap = with(density) { 10.dp.toPx() }
        val edgeMargin = with(density) { 24.dp.toPx() }

        val targetX = if (state.anchorWidth > 0f) {
            val rightOfTile = state.anchorX + state.anchorWidth + gap
            if (rightOfTile + menuW <= containerW - edgeMargin) {
                rightOfTile
            } else {
                (state.anchorX - menuW - gap).coerceAtLeast(edgeMargin)
            }
        } else {
            ((containerW - menuW) / 2f).coerceAtLeast(edgeMargin)
        }

        val targetY = if (state.anchorHeight > 0f) {
            state.anchorY.coerceIn(edgeMargin, (containerH - menuEstimatedH - edgeMargin).coerceAtLeast(edgeMargin))
        } else {
            ((containerH - menuEstimatedH) / 2f).coerceAtLeast(edgeMargin)
        }

        Column(
            modifier = Modifier
                .offset { IntOffset(targetX.roundToInt(), targetY.roundToInt()) }
                .width(menuWidthDp)
                .clip(theme.shapes.menuShape)
                .background(colors.background)
                .border(2.5.dp, colors.primary, theme.shapes.menuShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ContextMenuItem(
                icon = Icons.Rounded.PushPin,
                label = if (isPinned) "Unpin from Favorites" else "Pin to Favorites",
                onClick = onPinToggle,
                modifier = Modifier.focusRequester(firstItemFocus)
            )
            ContextMenuItem(
                icon = Icons.Rounded.OpenWith,
                label = "Move",
                onClick = onMove
            )
            ContextMenuItem(
                icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                label = if (isHidden) "Unhide App" else "Hide App",
                onClick = onHideToggle
            )
            ContextMenuItem(
                icon = Icons.Rounded.Info,
                label = "App Info",
                onClick = onAppInfo
            )
            ContextMenuItem(
                icon = Icons.Rounded.DeleteOutline,
                label = if (state.app.canUninstall) "Uninstall" else "App Details (System)",
                isDestructive = state.app.canUninstall,
                onClick = onUninstall
            )
        }
    }
}

@Composable
private fun ContextMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    var isFocused by remember { mutableStateOf(false) }

    val bg = when {
        isFocused -> colors.surfaceRaised
        else -> colors.surface
    }
    val fg = when {
        isDestructive -> colors.danger
        else -> colors.onSurface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(theme.shapes.menuItemShape)
            .background(bg)
            .border(
                width = if (isFocused) 2.dp else 0.dp,
                color = if (isFocused) {
                    if (isDestructive) colors.danger else colors.primary
                } else {
                    Color.Transparent
                },
                shape = theme.shapes.menuItemShape
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1
        )
    }
}
