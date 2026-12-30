package com.expressivetv.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expressivetv.launcher.data.AppEntry
import com.expressivetv.launcher.data.ContextMenuState
import com.expressivetv.launcher.data.IconFitMode
import com.expressivetv.launcher.data.IconPaddingMode
import com.expressivetv.launcher.input.UniversalKeyMapper
import com.expressivetv.launcher.ui.theme.LocalExpressiveTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(
    app: AppEntry,
    loadIcon: suspend (String) -> ImageBitmap?,
    labelInsideCard: Boolean,
    showLabel: Boolean,
    iconFitMode: IconFitMode,
    iconPaddingMode: IconPaddingMode,
    monochromeIcons: Boolean,
    isMoving: Boolean,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    onOpenContextMenu: (ContextMenuState) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors
    var isFocused by remember { mutableStateOf(false) }
    var tileBounds by remember { mutableStateOf(Rect.Zero) }
    var iconBitmap by remember(app.packageName) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(app.packageName) {
        iconBitmap = loadIcon(app.packageName)
    }

    val scope = rememberCoroutineScope()
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressTriggered by remember { mutableStateOf(false) }

    val targetScale = when {
        isMoving -> 1.05f
        isFocused -> theme.focusScaleFactor
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (theme.animationScale <= 0f) {
            snap()
        } else {
            spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium)
        },
        label = "appTileScale"
    )

    val borderColor = when {
        isMoving -> colors.secondary
        isFocused -> colors.primary
        else -> Color.Transparent
    }
    val borderWidth = if (isFocused || isMoving) 3.dp else 0.dp
    val monochromeFilter = remember(monochromeIcons) {
        if (monochromeIcons) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        } else {
            null
        }
    }

    val emitContextMenu = {
        onOpenContextMenu(
            ContextMenuState(
                app = app,
                anchorX = tileBounds.left,
                anchorY = tileBounds.top,
                anchorWidth = tileBounds.width,
                anchorHeight = tileBounds.height
            )
        )
    }

    Column(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (labelInsideCard) 1.06f else 1.04f)
                .onGloballyPositioned { coords ->
                    tileBounds = coords.boundsInRoot()
                }
                .clip(theme.shapes.tileShape)
                .background(colors.surface)
                .then(
                    if (borderWidth > 0.dp) {
                        Modifier.border(borderWidth, borderColor, theme.shapes.tileShape)
                    } else {
                        Modifier
                    }
                )
                .pointerInput(app.packageName) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Press &&
                                event.buttons.isSecondaryPressed
                            ) {
                                emitContextMenu()
                            }
                        }
                    }
                }
                .onPreviewKeyEvent { keyEvent ->
                    val native = keyEvent.nativeKeyEvent
                    val keyCode = native.keyCode
                    when {
                        UniversalKeyMapper.mapKeyCode(keyCode) ==
                            com.expressivetv.launcher.input.GlobalInputCommand.OPEN_CONTEXT_MENU &&
                            keyEvent.type == KeyEventType.KeyDown -> {
                            emitContextMenu()
                            true
                        }

                        UniversalKeyMapper.isConfirmKey(keyCode) &&
                            keyEvent.type == KeyEventType.KeyDown -> {
                            if (native.repeatCount == 0 && longPressJob == null) {
                                longPressTriggered = false
                                longPressJob = scope.launch {
                                    delay(500L)
                                    longPressTriggered = true
                                    emitContextMenu()
                                }
                            }
                            true
                        }

                        UniversalKeyMapper.isConfirmKey(keyCode) &&
                            keyEvent.type == KeyEventType.KeyUp -> {
                            longPressJob?.cancel()
                            longPressJob = null
                            if (!longPressTriggered) {
                                onClick()
                            }
                            longPressTriggered = false
                            true
                        }

                        else -> false
                    }
                }
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                    if (focusState.isFocused) {
                        onFocused()
                    } else {
                        longPressJob?.cancel()
                        longPressJob = null
                        longPressTriggered = false
                    }
                }
                .focusable()
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                    onLongClick = emitContextMenu
                )
                .padding(if (labelInsideCard) 12.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            if (labelInsideCard) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AppIconBadge(
                        label = app.label,
                        bitmap = iconBitmap,
                        fitMode = iconFitMode,
                        paddingFraction = iconPaddingMode.fraction,
                        colorFilter = monochromeFilter,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                    if (showLabel) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(100.dp * iconPaddingMode.fraction / 2f + 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AppIconBadge(
                        label = app.label,
                        bitmap = iconBitmap,
                        fitMode = iconFitMode,
                        paddingFraction = 0f,
                        colorFilter = monochromeFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (!labelInsideCard && showLabel) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isFocused) colors.onBackground else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AppIconBadge(
    label: String,
    bitmap: ImageBitmap?,
    fitMode: IconFitMode,
    paddingFraction: Float,
    colorFilter: ColorFilter?,
    modifier: Modifier = Modifier
) {
    val theme = LocalExpressiveTheme.current
    val colors = theme.colors

    Box(
        modifier = modifier
            .padding((paddingFraction * 44f).dp)
            .clip(theme.shapes.iconShape)
            .background(if (bitmap == null) colors.surfaceRaised else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = label,
                contentScale = if (fitMode == IconFitMode.FILL) {
                    ContentScale.Crop
                } else {
                    ContentScale.Fit
                },
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(theme.shapes.iconShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceRaised),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.take(2).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primary
                )
            }
        }
    }
}
