package com.expressivetv.launcher

import com.expressivetv.launcher.data.AnimationSpeed
import com.expressivetv.launcher.data.BackupSerializer
import com.expressivetv.launcher.data.ClockFormatMode
import com.expressivetv.launcher.data.CornerStyle
import com.expressivetv.launcher.data.ExpressivePaletteId
import com.expressivetv.launcher.data.FocusScaleStrength
import com.expressivetv.launcher.data.GridColumnMode
import com.expressivetv.launcher.data.IconFitMode
import com.expressivetv.launcher.data.IconPaddingMode
import com.expressivetv.launcher.data.LauncherSettings
import com.expressivetv.launcher.data.TypographyScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun exportAndImportRoundTripPreservesAllSettings() {
        val original = LauncherSettings(
            pinnedPackages = listOf("org.videolan.vlc", "com.kodi.tv"),
            hiddenPackages = setOf("com.example.hidden"),
            customOrderPackages = listOf("com.kodi.tv", "org.videolan.vlc"),
            hasSeededFavorites = true,
            dynamicColorEnabled = true,
            paletteId = ExpressivePaletteId.TEAL_OCEAN,
            cornerStyle = CornerStyle.CIRCLE,
            typographyScale = TypographyScale.COMPACT,
            animationSpeed = AnimationSpeed.OFF,
            focusScaleStrength = FocusScaleStrength.SUBTLE,
            iconFitMode = IconFitMode.FILL,
            iconPaddingMode = IconPaddingMode.GENEROUS,
            monochromeIcons = true,
            showFavoritesLabels = false,
            showAppsAndToolsRow = false,
            showDateOnHome = false,
            clockFormatMode = ClockFormatMode.H24,
            gridColumnMode = GridColumnMode.FIVE,
            privateDnsHostname = "one.one.one.one"
        )

        val json = BackupSerializer.exportToJson(original)
        val restored = BackupSerializer.importFromJson(json, LauncherSettings()).getOrThrow()

        assertEquals(original.pinnedPackages, restored.pinnedPackages)
        assertEquals(original.hiddenPackages, restored.hiddenPackages)
        assertEquals(original.customOrderPackages, restored.customOrderPackages)
        assertEquals(original.dynamicColorEnabled, restored.dynamicColorEnabled)
        assertEquals(original.paletteId, restored.paletteId)
        assertEquals(original.cornerStyle, restored.cornerStyle)
        assertEquals(original.typographyScale, restored.typographyScale)
        assertEquals(original.animationSpeed, restored.animationSpeed)
        assertEquals(original.focusScaleStrength, restored.focusScaleStrength)
        assertEquals(original.iconFitMode, restored.iconFitMode)
        assertEquals(original.iconPaddingMode, restored.iconPaddingMode)
        assertEquals(original.monochromeIcons, restored.monochromeIcons)
        assertEquals(original.showFavoritesLabels, restored.showFavoritesLabels)
        assertEquals(original.showAppsAndToolsRow, restored.showAppsAndToolsRow)
        assertEquals(original.showDateOnHome, restored.showDateOnHome)
        assertEquals(original.clockFormatMode, restored.clockFormatMode)
        assertEquals(original.gridColumnMode, restored.gridColumnMode)
        assertEquals(original.privateDnsHostname, restored.privateDnsHostname)
        assertTrue(restored.hasSeededFavorites)
    }

    @Test
    fun importRejectsInvalidJsonPayload() {
        val result = BackupSerializer.importFromJson("not-json", LauncherSettings())
        assertTrue(result.isFailure)
    }

    @Test
    fun importRejectsUnsupportedSchemaVersion() {
        val futureJson = """{"schemaVersion": 99, "pinnedPackages": []}"""
        val result = BackupSerializer.importFromJson(futureJson, LauncherSettings())
        assertTrue(result.isFailure)
    }
}
