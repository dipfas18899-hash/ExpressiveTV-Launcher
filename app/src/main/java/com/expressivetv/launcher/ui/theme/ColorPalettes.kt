package com.expressivetv.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import com.expressivetv.launcher.data.DynamicPaletteColors
import com.expressivetv.launcher.data.ExpressivePaletteId

data class ExpressiveColors(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceAlt: Color,
    val outline: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val danger: Color,
    val success: Color,
    val swatchPreview: Color
)

object ColorPalettes {

    private val BaseText = Color(0xFFF3EDF7)
    private val BaseMuted = Color(0xFFB4ACBF)
    private val DangerCoral = Color(0xFFF28B82)
    private val SuccessGreen = Color(0xFF6DD58C)

    val CoralSunset = ExpressiveColors(
        background = Color(0xFF1B1822),
        surface = Color(0xFF2A2535),
        surfaceRaised = Color(0xFF342E41),
        surfaceAlt = Color(0xFF231F2C),
        outline = Color(0xFF474056),
        primary = Color(0xFFFFB4A2),
        onPrimary = Color(0xFF1B1822),
        secondary = Color(0xFFD0BCFF),
        onBackground = BaseText,
        onSurface = BaseText,
        onSurfaceMuted = BaseMuted,
        danger = DangerCoral,
        success = SuccessGreen,
        swatchPreview = Color(0xFFFFB4A2)
    )

    val LavenderMist = ExpressiveColors(
        background = Color(0xFF171521),
        surface = Color(0xFF252236),
        surfaceRaised = Color(0xFF302C45),
        surfaceAlt = Color(0xFF1F1C2D),
        outline = Color(0xFF443E5C),
        primary = Color(0xFFD0BCFF),
        onPrimary = Color(0xFF171521),
        secondary = Color(0xFFB6C8FF),
        onBackground = BaseText,
        onSurface = BaseText,
        onSurfaceMuted = Color(0xFFB2ABC2),
        danger = DangerCoral,
        success = SuccessGreen,
        swatchPreview = Color(0xFFD0BCFF)
    )

    val TealOcean = ExpressiveColors(
        background = Color(0xFF121C1F),
        surface = Color(0xFF1F2D31),
        surfaceRaised = Color(0xFF283A3F),
        surfaceAlt = Color(0xFF182427),
        outline = Color(0xFF3A4F55),
        primary = Color(0xFF14B8A6),
        onPrimary = Color(0xFF0E181A),
        secondary = Color(0xFF8BE4DB),
        onBackground = Color(0xFFEDF6F6),
        onSurface = Color(0xFFEDF6F6),
        onSurfaceMuted = Color(0xFFA2B8BA),
        danger = DangerCoral,
        success = SuccessGreen,
        swatchPreview = Color(0xFF009688)
    )

    val AmberGold = ExpressiveColors(
        background = Color(0xFF1D1913),
        surface = Color(0xFF2D271E),
        surfaceRaised = Color(0xFF3A3226),
        surfaceAlt = Color(0xFF252018),
        outline = Color(0xFF524737),
        primary = Color(0xFFFFC107),
        onPrimary = Color(0xFF1D1913),
        secondary = Color(0xFFFFD885),
        onBackground = Color(0xFFF7F2E8),
        onSurface = Color(0xFFF7F2E8),
        onSurfaceMuted = Color(0xFFC2B7A3),
        danger = DangerCoral,
        success = SuccessGreen,
        swatchPreview = Color(0xFFFFC107)
    )

    val MintLeaf = ExpressiveColors(
        background = Color(0xFF131D16),
        surface = Color(0xFF202E24),
        surfaceRaised = Color(0xFF2A3C2F),
        surfaceAlt = Color(0xFF19251D),
        outline = Color(0xFF3D5243),
        primary = Color(0xFF66CC6E),
        onPrimary = Color(0xFF101A12),
        secondary = Color(0xFFA8E6B0),
        onBackground = Color(0xFFEDF6EE),
        onSurface = Color(0xFFEDF6EE),
        onSurfaceMuted = Color(0xFFA5BFA8),
        danger = DangerCoral,
        success = Color(0xFF7BE88C),
        swatchPreview = Color(0xFF66C76A)
    )

    val RoseBerry = ExpressiveColors(
        background = Color(0xFF1F141B),
        surface = Color(0xFF30202A),
        surfaceRaised = Color(0xFF3D2935),
        surfaceAlt = Color(0xFF281A22),
        outline = Color(0xFF563C4B),
        primary = Color(0xFFE91E63),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFFFA6C5),
        onBackground = Color(0xFFF8EEF3),
        onSurface = Color(0xFFF8EEF3),
        onSurfaceMuted = Color(0xFFC4AAB7),
        danger = Color(0xFFFF8A80),
        success = SuccessGreen,
        swatchPreview = Color(0xFFE91E63)
    )

    fun forPreset(id: ExpressivePaletteId): ExpressiveColors = when (id) {
        ExpressivePaletteId.CORAL_SUNSET -> CoralSunset
        ExpressivePaletteId.LAVENDER_MIST -> LavenderMist
        ExpressivePaletteId.TEAL_OCEAN -> TealOcean
        ExpressivePaletteId.AMBER_GOLD -> AmberGold
        ExpressivePaletteId.MINT_LEAF -> MintLeaf
        ExpressivePaletteId.ROSE_BERRY -> RoseBerry
    }

    fun fromDynamic(dynamic: DynamicPaletteColors): ExpressiveColors {
        val primary = Color(dynamic.primaryArgb.toInt())
        val secondary = Color(dynamic.secondaryArgb.toInt())
        val background = Color(dynamic.backgroundArgb.toInt())
        val surface = Color(dynamic.surfaceArgb.toInt())
        val raised = Color(dynamic.surfaceContainerHighArgb.toInt())
        val onPrimary = if (relativeLuminance(primary) > 0.42f) {
            Color(0xFF16131C)
        } else {
            Color(0xFFFFFFFF)
        }
        val outline = blendColor(surface, BaseText, 0.16f)
        val surfaceAlt = blendColor(background, surface, 0.55f)
        return ExpressiveColors(
            background = background,
            surface = surface,
            surfaceRaised = raised,
            surfaceAlt = surfaceAlt,
            outline = outline,
            primary = primary,
            onPrimary = onPrimary,
            secondary = secondary,
            onBackground = BaseText,
            onSurface = BaseText,
            onSurfaceMuted = BaseMuted,
            danger = DangerCoral,
            success = SuccessGreen,
            swatchPreview = primary
        )
    }

    fun resolve(
        presetId: ExpressivePaletteId,
        dynamicColorEnabled: Boolean,
        dynamicPalette: DynamicPaletteColors?
    ): ExpressiveColors {
        return if (dynamicColorEnabled && dynamicPalette != null) {
            fromDynamic(dynamicPalette)
        } else {
            forPreset(presetId)
        }
    }

    fun relativeLuminance(color: Color): Float {
        return 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    }

    private fun blendColor(a: Color, b: Color, ratio: Float): Color {
        val clamped = ratio.coerceIn(0f, 1f)
        return Color(
            red = a.red * (1f - clamped) + b.red * clamped,
            green = a.green * (1f - clamped) + b.green * clamped,
            blue = a.blue * (1f - clamped) + b.blue * clamped,
            alpha = 1f
        )
    }
}
