package com.expressivetv.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdate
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.expressivetv.launcher.data.RemoteReleaseInfo
import com.expressivetv.launcher.data.UpdateDownloadState
import com.expressivetv.launcher.system.SystemActions
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun ExpressiveUpdateModal(
    currentVersion: String,
    release: RemoteReleaseInfo,
    downloadState: UpdateDownloadState,
    selectedSnoozeMinutes: Int,
    onSelectSnoozeMinutes: (Int) -> Unit,
    onUpdateNow: () -> Unit,
    onInstallReadyApk: () -> Unit,
    onGrantInstallPermission: () -> Unit,
    onMaybeLater: (Int) -> Unit,
    onOpenReleasePage: () -> Unit
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    val primaryFocus = remember { FocusRequester() }

    LaunchedEffect(release.tagName) {
        runCatching { primaryFocus.requestFocus() }
    }

    Dialog(
        onDismissRequest = {
            if (downloadState !is UpdateDownloadState.Downloading) {
                onMaybeLater(selectedSnoozeMinutes)
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = downloadState !is UpdateDownloadState.Downloading,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .clip(theme.shapes.menuShape)
                .background(colors.surface)
                .border(2.5.dp, colors.primary, theme.shapes.menuShape)
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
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
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Update Required",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface
                    )
                    val assetSizeText = release.apkAsset?.sizeBytes?.takeIf { it > 0L }
                        ?.let { " • ${SystemActions.formatBytes(it)}" }
                        ?: ""
                    Text(
                        text = "v$currentVersion  →  ${release.tagName}$assetSizeText",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.secondary
                    )
                }
            }

            // Changelog box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp, max = 180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.background)
                    .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "RELEASE NOTES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.secondary
                )
                Text(
                    text = release.changelog.ifBlank {
                        "A new release (${release.tagName}) is available on GitHub with improvements and fixes."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface
                )
            }

            // Real download progress / error / ready states
            when (downloadState) {
                is UpdateDownloadState.Downloading -> {
                    val pct = (downloadState.fraction * 100f).toInt()
                    val progressText = if (downloadState.totalBytes > 0L) {
                        "Downloading $pct%  •  ${SystemActions.formatBytes(downloadState.downloadedBytes)} / ${SystemActions.formatBytes(downloadState.totalBytes)}"
                    } else {
                        "Downloading ${SystemActions.formatBytes(downloadState.downloadedBytes)}..."
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = progressText,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.background)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(downloadState.fraction.coerceAtLeast(0.03f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.primary)
                            )
                        }
                    }
                }

                is UpdateDownloadState.ReadyToInstall -> {
                    Text(
                        text = "Download complete and verified. Tap Install Update to finish.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.success
                    )
                }

                is UpdateDownloadState.NeedsInstallPermission -> {
                    Text(
                        text = "Update downloaded. Allow \"Install unknown apps\" for ExpressiveTV to launch the Android installer.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primary
                    )
                }

                is UpdateDownloadState.Error -> {
                    Text(
                        text = downloadState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.danger
                    )
                }

                UpdateDownloadState.Idle -> Unit
            }

            // Snooze duration quick choice
            if (downloadState !is UpdateDownloadState.Downloading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = colors.onSurfaceMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Remind me in",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceMuted
                        )
                    }
                    ExpressiveSegmentedSelector(
                        options = listOf(10, 30),
                        selectedOption = selectedSnoozeMinutes,
                        labelProvider = { "$it min" },
                        onSelect = onSelectSnoozeMinutes
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            // Primary / Secondary Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (release.apkAsset == null && release.htmlUrl.isNotBlank()) {
                    ExpressivePillButton(
                        text = "Open Release",
                        leadingIcon = Icons.Rounded.OpenInBrowser,
                        isPrimary = true,
                        onClick = onOpenReleasePage,
                        modifier = Modifier.focusRequester(primaryFocus)
                    )
                } else {
                    ExpressivePillButton(
                        text = "Maybe Later ($selectedSnoozeMinutes min)",
                        isPrimary = false,
                        isOutlined = true,
                        enabled = downloadState !is UpdateDownloadState.Downloading,
                        onClick = { onMaybeLater(selectedSnoozeMinutes) }
                    )

                    when (downloadState) {
                        is UpdateDownloadState.Downloading -> {
                            ExpressivePillButton(
                                text = "Downloading...",
                                isPrimary = true,
                                enabled = false,
                                onClick = {}
                            )
                        }

                        is UpdateDownloadState.ReadyToInstall -> {
                            ExpressivePillButton(
                                text = "Install Update",
                                leadingIcon = Icons.Rounded.InstallMobile,
                                isPrimary = true,
                                onClick = onInstallReadyApk,
                                modifier = Modifier.focusRequester(primaryFocus)
                            )
                        }

                        is UpdateDownloadState.NeedsInstallPermission -> {
                            ExpressivePillButton(
                                text = "Allow & Install",
                                leadingIcon = Icons.Rounded.InstallMobile,
                                isPrimary = true,
                                onClick = onGrantInstallPermission,
                                modifier = Modifier.focusRequester(primaryFocus)
                            )
                        }

                        else -> {
                            ExpressivePillButton(
                                text = if (downloadState is UpdateDownloadState.Error) {
                                    "Retry Update"
                                } else {
                                    "Update Now"
                                },
                                leadingIcon = Icons.Rounded.Download,
                                isPrimary = true,
                                onClick = onUpdateNow,
                                modifier = Modifier.focusRequester(primaryFocus)
                            )
                        }
                    }
                }
            }
        }
    }
}
