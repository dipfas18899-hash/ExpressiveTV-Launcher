package com.expressivetv.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expressivetv.launcher.data.OnboardingStep
import com.expressivetv.launcher.data.PermissionsSnapshot
import com.expressivetv.launcher.ui.components.ExpressivePillButton
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun OnboardingScreen(
    permissions: PermissionsSnapshot,
    adbCommand: String,
    isWalkingQueue: Boolean,
    onAllowAll: () -> Unit,
    onRequestStep: (OnboardingStep) -> Unit,
    onCopyAdbCommand: () -> Unit,
    onSkipOrContinue: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    val primaryFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { primaryFocus.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 44.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "QUICK SETUP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = colors.secondary
                    )
                    Text(
                        text = "Grant Permissions",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.onBackground
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.surface)
                    .border(1.2.dp, colors.outline, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "${permissions.grantedCount} / ${permissions.requiredCount} Granted",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (permissions.allInteractiveGranted) colors.success else colors.primary
                )
            }
        }

        Text(
            text = "Grant permissions once so wallpapers, one-tap updates, real app cache sizes, and default HOME launching work seamlessly. Every step is optional and can be reopened in Settings → System & Tweaks.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceMuted
        )

        // Checklist Grid (2 columns for TV widescreen density)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PermissionRowCard(
                    icon = Icons.Rounded.Notifications,
                    title = "Notifications & Local Media",
                    subtitle = "Update alerts (Android 13+) & local wallpaper picker",
                    granted = permissions.runtimeBundleGranted,
                    actionLabel = "Allow",
                    onAction = { onRequestStep(OnboardingStep.RUNTIME_PERMISSIONS) },
                    modifier = Modifier.weight(1f)
                )
                PermissionRowCard(
                    icon = Icons.Rounded.InstallMobile,
                    title = "Install Unknown Apps",
                    subtitle = "Required for one-tap in-app APK updates",
                    granted = permissions.installUnknownAppsGranted,
                    actionLabel = "Open",
                    onAction = { onRequestStep(OnboardingStep.INSTALL_UNKNOWN_APPS) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PermissionRowCard(
                    icon = Icons.Rounded.Storage,
                    title = "Usage Access",
                    subtitle = "Reads real app cache & storage usage stats",
                    granted = permissions.usageAccessGranted,
                    actionLabel = "Open",
                    onAction = { onRequestStep(OnboardingStep.USAGE_ACCESS) },
                    modifier = Modifier.weight(1f)
                )
                PermissionRowCard(
                    icon = Icons.Rounded.Settings,
                    title = "Modify System Settings",
                    subtitle = "Allows launcher system preference adjustments",
                    granted = permissions.writeSettingsGranted,
                    actionLabel = "Open",
                    onAction = { onRequestStep(OnboardingStep.WRITE_SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PermissionRowCard(
                    icon = Icons.Rounded.Home,
                    title = "Default Launcher",
                    subtitle = "Opens ExpressiveTV when pressing the HOME button",
                    granted = permissions.defaultLauncherGranted,
                    actionLabel = "Set Default",
                    onAction = { onRequestStep(OnboardingStep.DEFAULT_LAUNCHER) },
                    modifier = Modifier.weight(1f)
                )

                // Optional ADB-only WRITE_SECURE_SETTINGS card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(theme.shapes.cardShape)
                        .background(colors.surface)
                        .border(
                            width = 1.2.dp,
                            color = if (permissions.writeSecureSettingsGranted) colors.success else colors.outline,
                            shape = theme.shapes.cardShape
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Terminal,
                                contentDescription = null,
                                tint = if (permissions.writeSecureSettingsGranted) colors.success else colors.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Secure Settings",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface
                            )
                        }
                        StatusBadge(
                            text = if (permissions.writeSecureSettingsGranted) "Granted" else "Optional ADB",
                            isPositive = permissions.writeSecureSettingsGranted
                        )
                    }
                    Text(
                        text = if (permissions.writeSecureSettingsGranted) {
                            "Private DNS Ad-Blocker & system animation speed enabled."
                        } else {
                            "Android blocks self-granting this on non-root devices. Run once via ADB for Private DNS & animation scale:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceMuted
                    )
                    if (!permissions.writeSecureSettingsGranted) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.background)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = adbCommand,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            ExpressivePillButton(
                                text = "Copy",
                                leadingIcon = Icons.Rounded.ContentCopy,
                                isPrimary = false,
                                isOutlined = true,
                                onClick = onCopyAdbCommand
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Bottom CTAs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isWalkingQueue) {
                    "Guided setup active — grant or press Back to advance to the next permission."
                } else {
                    "You can skip anytime and reopen this screen from Settings → System & Tweaks."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceMuted,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ExpressivePillButton(
                    text = if (permissions.allInteractiveGranted) "Continue to Home" else "Skip / Continue",
                    isPrimary = permissions.allInteractiveGranted,
                    isOutlined = !permissions.allInteractiveGranted,
                    onClick = onSkipOrContinue
                )
                if (!permissions.allInteractiveGranted) {
                    ExpressivePillButton(
                        text = if (isWalkingQueue) "Continue Setup" else "Allow All Permissions",
                        isPrimary = true,
                        onClick = onAllowAll,
                        modifier = Modifier.focusRequester(primaryFocus)
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Column(
        modifier = modifier
            .clip(theme.shapes.cardShape)
            .background(colors.surface)
            .border(
                width = 1.2.dp,
                color = if (granted) colors.success else colors.outline,
                shape = theme.shapes.cardShape
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = null,
                    tint = if (granted) colors.success else colors.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
            }
            StatusBadge(
                text = if (granted) "Granted" else "Pending",
                isPositive = granted
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceMuted,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            )
            if (!granted) {
                ExpressivePillButton(
                    text = actionLabel,
                    isPrimary = false,
                    isOutlined = true,
                    onClick = onAction
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, isPositive: Boolean) {
    val colors = LocalExpressiveTheme.current.colors
    val accent = if (isPositive) colors.success else colors.primary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.background)
            .border(1.dp, accent, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}
