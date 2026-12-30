package com.expressivetv.launcher.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.expressivetv.launcher.data.AnimationSpeed
import com.expressivetv.launcher.data.CornerStyle
import com.expressivetv.launcher.data.FocusScaleStrength
import com.expressivetv.launcher.data.LauncherSettings

@Immutable
data class ExpressiveShapeTokens(
    val tileShape: CornerBasedShape,
    val iconShape: CornerBasedShape,
    val cardShape: CornerBasedShape,
    val menuShape: CornerBasedShape,
    val menuItemShape: CornerBasedShape
)

@Immutable
data class ExpressiveThemeState(
    val colors: ExpressiveColors,
    val shapes: ExpressiveShapeTokens,
    val cornerStyle: CornerStyle,
    val animationScale: Float,
    val focusScaleFactor: Float
) {
    fun durationMillis(baseMs: Int): Int {
        return if (animationScale <= 0f) 0 else (baseMs * animationScale).toInt().coerceAtLeast(1)
    }
}

val LocalExpressiveTheme = staticCompositionLocalOf {
    ExpressiveThemeState(
        colors = ColorPalettes.CoralSunset,
        shapes = shapeTokensFor(CornerStyle.SQUIRCLE),
        cornerStyle = CornerStyle.SQUIRCLE,
        animationScale = AnimationSpeed.FAST.scale,
        focusScaleFactor = FocusScaleStrength.EXPRESSIVE.factor
    )
}

fun shapeTokensFor(style: CornerStyle): ExpressiveShapeTokens = when (style) {
    CornerStyle.CIRCLE -> ExpressiveShapeTokens(
        tileShape = CircleShape,
        iconShape = CircleShape,
        cardShape = RoundedCornerShape(32.dp),
        menuShape = RoundedCornerShape(26.dp),
        menuItemShape = RoundedCornerShape(50)
    )

    CornerStyle.SQUIRCLE -> ExpressiveShapeTokens(
        tileShape = RoundedCornerShape(24.dp),
        iconShape = RoundedCornerShape(20.dp),
        cardShape = RoundedCornerShape(20.dp),
        menuShape = RoundedCornerShape(20.dp),
        menuItemShape = RoundedCornerShape(14.dp)
    )

    CornerStyle.ROUNDED -> ExpressiveShapeTokens(
        tileShape = RoundedCornerShape(14.dp),
        iconShape = RoundedCornerShape(10.dp),
        cardShape = RoundedCornerShape(12.dp),
        menuShape = RoundedCornerShape(12.dp),
        menuItemShape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun ExpressiveLauncherTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    val palette = ColorPalettes.resolve(
        presetId = settings.paletteId,
        dynamicColorEnabled = settings.dynamicColorEnabled,
        dynamicPalette = settings.dynamicPalette
    )
    val shapeTokens = shapeTokensFor(settings.cornerStyle)
    val themeState = ExpressiveThemeState(
        colors = palette,
        shapes = shapeTokens,
        cornerStyle = settings.cornerStyle,
        animationScale = settings.animationSpeed.scale,
        focusScaleFactor = settings.focusScaleStrength.factor
    )

    val materialColorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        secondary = palette.secondary,
        onSecondary = palette.background,
        background = palette.background,
        onBackground = palette.onBackground,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceRaised,
        onSurfaceVariant = palette.onSurfaceMuted,
        outline = palette.outline,
        error = palette.danger,
        onError = palette.background
    )

    val materialShapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = shapeTokens.cardShape,
        large = shapeTokens.tileShape
    )

    CompositionLocalProvider(LocalExpressiveTheme provides themeState) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = buildExpressiveTypography(settings.typographyScale),
            shapes = materialShapes,
            content = content
        )
    }
}
