package com.expressivetv.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expressivetv.launcher.data.BatteryStatus
import com.expressivetv.launcher.data.ClockFormatMode
import com.expressivetv.launcher.data.NavTab
import com.expressivetv.launcher.data.NetworkStatus
import com.expressivetv.launcher.data.SettingsSection
import com.expressivetv.launcher.system.SystemActions
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun rememberCurrentDateTick(): Date {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            val millisIntoMinute = System.currentTimeMillis() % 60_000L
            delay((60_000L - millisIntoMinute).coerceAtLeast(1_000L))
        }
    }
    return now
}

@Composable
fun HomeTopBar(
    activeTab: NavTab,
    networkStatus: NetworkStatus,
    clockFormatMode: ClockFormatMode,
    showDate: Boolean,
    onSelectTab: (NavTab) -> Unit,
    onNetworkClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val now = rememberCurrentDateTick()
    val clockText = remember(now, clockFormatMode) {
        SystemActions.formatClock(context, now, clockFormatMode)
    }
    val dateText = remember(now) { SystemActions.formatDate(now) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEach { tab ->
                TopNavPill(
                    label = tab.label,
                    selected = tab == activeTab,
                    onClick = { onSelectTab(tab) }
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusTextPill(text = clockText)
            if (showDate) {
                StatusTextPill(text = dateText)
            }
            ConnectivityPill(
                networkStatus = networkStatus,
                onClick = onNetworkClick
            )
            ProfileAvatarPill(onClick = onAvatarClick)
        }
    }
}

@Composable
fun DrawerTopBar(
    title: String,
    appCount: Int,
    searchQuery: String,
    focusSearchTrigger: Int,
    networkStatus: NetworkStatus,
    clockFormatMode: ClockFormatMode,
    onBadgeClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNetworkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    val context = LocalContext.current
    val now = rememberCurrentDateTick()
    val clockText = remember(now, clockFormatMode) {
        SystemActions.formatClock(context, now, clockFormatMode)
    }
    val searchFocusRequester = remember { FocusRequester() }
    var searchFocused by remember { mutableStateOf(false) }

    LaunchedEffect(focusSearchTrigger) {
        if (focusSearchTrigger > 0) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val countLabel = if (appCount == 1) "1 App" else "$appCount Apps"

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        var badgeFocused by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.surface)
                .border(
                    width = if (badgeFocused) 2.5.dp else 1.dp,
                    color = if (badgeFocused) colors.primary else colors.outline,
                    shape = RoundedCornerShape(50)
                )
                .onFocusChanged { badgeFocused = it.isFocused }
                .focusable()
                .clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBadgeClick
                )
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Text(
                text = "•",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurfaceMuted
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceMuted
            )
        }

        // Solid pill search bar matching Screenshot 2
        Row(
            modifier = Modifier
                .width(410.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.surface)
                .border(
                    width = if (searchFocused) 2.5.dp else 1.dp,
                    color = if (searchFocused) colors.primary else colors.outline,
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 18.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search apps",
                tint = if (searchFocused) colors.primary else colors.onSurfaceMuted,
                modifier = Modifier.size(20.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search apps...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceMuted,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {}),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(searchFocusRequester)
                        .onFocusChanged { searchFocused = it.isFocused }
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = colors.onSurfaceMuted,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable { onSearchQueryChange("") }
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = clockText,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            ConnectivityPill(
                networkStatus = networkStatus,
                onClick = onNetworkClick,
                compact = true
            )
        }
    }
}

@Composable
fun SettingsTopBar(
    section: SettingsSection,
    networkStatus: NetworkStatus,
    batteryStatus: BatteryStatus,
    clockFormatMode: ClockFormatMode,
    onBackHome: () -> Unit,
    onNetworkClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    val context = LocalContext.current
    val now = rememberCurrentDateTick()
    val clockText = remember(now, clockFormatMode) {
        SystemActions.formatClock(context, now, clockFormatMode)
    }
    var backFocused by remember { mutableStateOf(false) }

    val isSystemTweaks = section == SettingsSection.SYSTEM_TWEAKS

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (backFocused) {
                        Modifier.border(2.dp, colors.primary, RoundedCornerShape(14.dp))
                    } else {
                        Modifier
                    }
                )
                .onFocusChanged { backFocused = it.isFocused }
                .focusable()
                .clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBackHome
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isSystemTweaks) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Back to Home",
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Launcher Settings",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceMuted
                    )
                    Text(
                        text = section.breadcrumb,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Back to Home",
                    tint = colors.onSurface,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = clockText,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            if (isSystemTweaks) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface)
                        .clickable(
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onNetworkClick
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (batteryStatus.isPresent) {
                        Icon(
                            imageVector = if (batteryStatus.isCharging) {
                                Icons.Rounded.BatteryChargingFull
                            } else {
                                Icons.Rounded.BatteryStd
                            },
                            contentDescription = "Battery ${batteryStatus.percent}%",
                            tint = colors.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    ConnectivityIcon(networkStatus = networkStatus)
                }
            } else {
                ConnectivityPill(
                    networkStatus = networkStatus,
                    onClick = onNetworkClick,
                    compact = true
                )
                ProfileAvatarPill(onClick = onAvatarClick)
            }
        }
    }
}

@Composable
private fun TopNavPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused && theme.focusScaleFactor > 1f) 1.05f else 1f,
        animationSpec = if (theme.animationScale <= 0f) {
            snap()
        } else {
            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        },
        label = "navPillScale"
    )

    val bg = if (selected) colors.primary else colors.surface
    val fg = if (selected) colors.onPrimary else colors.onSurface
    val borderColor = when {
        isFocused && selected -> colors.onSurface
        isFocused -> colors.primary
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(50))
            .background(bg)
            .then(
                if (isFocused) {
                    Modifier.border(2.5.dp, borderColor, RoundedCornerShape(50))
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
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatusTextPill(text: String) {
    val colors = LocalExpressiveTheme.current.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun ConnectivityPill(
    networkStatus: NetworkStatus,
    onClick: () -> Unit,
    compact: Boolean = false
) {
    val colors = LocalExpressiveTheme.current.colors
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(if (compact) 36.dp else 40.dp)
            .clip(CircleShape)
            .background(if (compact) Color.Transparent else colors.surface)
            .then(
                if (isFocused) {
                    Modifier.border(2.dp, colors.primary, CircleShape)
                } else {
                    Modifier
                }
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        ConnectivityIcon(networkStatus = networkStatus)
    }
}

@Composable
private fun ConnectivityIcon(networkStatus: NetworkStatus) {
    val colors = LocalExpressiveTheme.current.colors
    val icon = when {
        !networkStatus.isConnected -> Icons.Rounded.WifiOff
        networkStatus.isEthernet -> Icons.Rounded.SettingsEthernet
        else -> Icons.Rounded.Wifi
    }
    val tint = if (networkStatus.isConnected) colors.onSurface else colors.danger
    val desc = when {
        !networkStatus.isConnected -> "Offline"
        networkStatus.isEthernet -> "Ethernet connected"
        else -> "Wi-Fi connected"
    }
    Icon(
        imageVector = icon,
        contentDescription = desc,
        tint = tint,
        modifier = Modifier.size(19.dp)
    )
}

@Composable
private fun ProfileAvatarPill(onClick: () -> Unit) {
    val colors = LocalExpressiveTheme.current.colors
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(colors.surfaceRaised)
            .border(
                width = if (isFocused) 2.5.dp else 2.dp,
                color = if (isFocused) colors.primary else colors.outline,
                shape = CircleShape
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = "Launcher profile and settings",
            tint = colors.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}
