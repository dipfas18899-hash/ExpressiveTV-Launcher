package com.expressivetv.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.expressivetv.launcher.data.PermissionPromptState
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme

@Composable
fun ExpressivePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    isOutlined: Boolean = false,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused && theme.focusScaleFactor > 1f) 1.04f else 1f,
        animationSpec = if (theme.animationScale <= 0f) {
            snap()
        } else {
            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        },
        label = "pillScale"
    )

    val bg = when {
        isPrimary -> colors.primary
        isOutlined -> colors.surface
        else -> colors.surfaceRaised
    }
    val fg = when {
        isPrimary -> colors.onPrimary
        else -> colors.onSurface
    }
    val borderColor = when {
        isFocused && isPrimary -> colors.onSurface
        isFocused -> colors.primary
        isOutlined -> colors.outline
        else -> Color.Transparent
    }
    val borderWidth = if (isFocused) 2.5.dp else if (isOutlined) 1.2.dp else 0.dp

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .clip(RoundedCornerShape(50))
            .background(bg)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(borderWidth, borderColor, RoundedCornerShape(50))
                } else {
                    Modifier
                }
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(enabled)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ExpressiveToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    var isFocused by remember { mutableStateOf(false) }

    val thumbOffsetFraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (theme.animationScale <= 0f) {
            snap()
        } else {
            tween(durationMillis = theme.durationMillis(180))
        },
        label = "switchOffset"
    )

    val trackColor = if (checked) colors.primary else colors.surfaceRaised
    val thumbColor = if (checked) colors.onPrimary else colors.onSurfaceMuted
    val borderColor = if (isFocused) colors.primary else colors.outline

    Box(
        modifier = modifier
            .size(width = 58.dp, height = 34.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .border(
                width = if (isFocused) 2.5.dp else 1.2.dp,
                color = if (isFocused && checked) colors.onSurface else borderColor,
                shape = RoundedCornerShape(50)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(enabled)
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = thumbOffsetFraction * (24.dp.toPx())
                }
                .size(26.dp)
                .clip(CircleShape)
                .background(thumbColor),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun <T> ExpressiveSegmentedSelector(
    options: List<T>,
    selectedOption: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceAlt)
            .border(1.2.dp, colors.outline, RoundedCornerShape(50))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val selected = option == selectedOption
            var isFocused by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) colors.primary else Color.Transparent)
                    .then(
                        if (isFocused) {
                            Modifier.border(
                                width = 2.dp,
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
                        indication = null
                    ) { onSelect(option) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelProvider(option),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) colors.onPrimary else colors.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ExpressiveStepSlider(
    labels: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { idx, label ->
                var isFocused by remember { mutableStateOf(false) }
                val isSelected = idx == selectedIndex
                val isFilled = idx <= selectedIndex

                if (idx > 0) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .background(if (isFilled) colors.primary else colors.outline)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                        .then(
                            if (isFocused) {
                                Modifier.border(2.dp, colors.onSurface, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .onFocusChanged { isFocused = it.isFocused }
                        .focusable()
                        .clickable(
                            role = Role.RadioButton,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectIndex(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 18.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (isFilled) colors.primary else colors.outline)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isSelected) colors.onSurface else colors.onSurfaceMuted,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectIndex(idx) }
                )
            }
        }
    }
}

@Composable
fun ExpressivePermissionDialog(
    state: PermissionPromptState,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onCopyCommand: (String) -> Unit,
    onSecondaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(theme.shapes.menuShape)
                .background(colors.surface)
                .border(2.dp, colors.primary, theme.shapes.menuShape)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.commandToCopy != null) {
                            Icons.Rounded.Settings
                        } else {
                            Icons.Rounded.Storage
                        },
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface
                )
            }

            Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceMuted
            )

            if (state.commandToCopy != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.background)
                        .border(1.dp, colors.outline, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = state.commandToCopy,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary
                    )
                    ExpressivePillButton(
                        text = "Copy ADB Command",
                        leadingIcon = Icons.Rounded.ContentCopy,
                        isPrimary = false,
                        isOutlined = true,
                        onClick = { onCopyCommand(state.commandToCopy) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                if (onSecondaryAction != null && secondaryActionLabel != null) {
                    ExpressivePillButton(
                        text = secondaryActionLabel,
                        isPrimary = false,
                        isOutlined = true,
                        onClick = onSecondaryAction
                    )
                }
                ExpressivePillButton(
                    text = "Close",
                    isPrimary = false,
                    onClick = onDismiss
                )
                ExpressivePillButton(
                    text = state.actionLabel,
                    isPrimary = true,
                    onClick = onOpenSettings
                )
            }
        }
    }
}
