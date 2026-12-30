package com.expressivetv.launcher

import androidx.compose.ui.graphics.Color
import com.expressivetv.launcher.data.DynamicPaletteColors
import com.expressivetv.launcher.data.ExpressivePaletteId
import com.expressivetv.launcher.ui.theme.ColorPalettes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPalettesTest {

    @Test
    fun allSixPresetsAreStrictlyOpaque() {
        ExpressivePaletteId.entries.forEach { id ->
            val p = ColorPalettes.forPreset(id)
            assertEquals(1f, p.background.alpha, 0.001f)
            assertEquals(1f, p.surface.alpha, 0.001f)
            assertEquals(1f, p.surfaceRaised.alpha, 0.001f)
            assertEquals(1f, p.primary.alpha, 0.001f)
            assertEquals(1f, p.secondary.alpha, 0.001f)
        }
    }

    @Test
    fun defaultCoralSunsetMatchesExactDesignTokens() {
        val coral = ColorPalettes.forPreset(ExpressivePaletteId.CORAL_SUNSET)
        assertEquals(Color(0xFF1B1822), coral.background)
        assertEquals(Color(0xFF2A2535), coral.surface)
        assertEquals(Color(0xFFFFB4A2), coral.primary)
        assertEquals(Color(0xFFD0BCFF), coral.secondary)
    }

    @Test
    fun dynamicPaletteOverridesPresetWhenEnabled() {
        val dyn = DynamicPaletteColors(
            primaryArgb = 0xFF7CE8FFL,
            secondaryArgb = 0xFFB8E8FFL,
            backgroundArgb = 0xFF10191CL,
            surfaceArgb = 0xFF1C292EL,
            surfaceContainerHighArgb = 0xFF27363CL
        )
        val resolved = ColorPalettes.resolve(
            presetId = ExpressivePaletteId.CORAL_SUNSET,
            dynamicColorEnabled = true,
            dynamicPalette = dyn
        )
        assertEquals(Color(0xFF10191C), resolved.background)
        assertEquals(Color(0xFF1C292E), resolved.surface)
        assertTrue(resolved.onPrimary != resolved.primary)
    }
}
